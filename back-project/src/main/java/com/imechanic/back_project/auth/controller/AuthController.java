package com.imechanic.back_project.auth.controller;

import com.imechanic.back_project.auth.controller.request.ActivateAccountRequest;
import com.imechanic.back_project.auth.controller.request.ChangePasswordRequest;
import com.imechanic.back_project.auth.controller.request.ConfirmAccountRequest;
import com.imechanic.back_project.auth.controller.request.EmailRequest;
import com.imechanic.back_project.auth.controller.request.LoginRequest;
import com.imechanic.back_project.auth.controller.request.ResetPasswordRequest;
import com.imechanic.back_project.auth.controller.response.AuthSessionResponse;
import com.imechanic.back_project.auth.controller.response.CsrfTokenResponse;
import com.imechanic.back_project.auth.controller.response.CurrentUserResponse;
import com.imechanic.back_project.auth.service.AuthResult;
import com.imechanic.back_project.auth.service.AuthService;
import com.imechanic.back_project.auth.service.ClientInfo;
import com.imechanic.back_project.common.exception.UnauthenticatedException;
import com.imechanic.back_project.common.logging.RequestLogContext;
import com.imechanic.back_project.common.security.AuthCookieService;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.MessageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sesión y cuenta. Los registros están en sus módulos: /api/auth/register/workshop y /api/auth/register/customer.
 * Los tokens viajan solo en cookies HttpOnly (nunca en el cuerpo de la respuesta).
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio y cierre de sesión, enlaces del correo y contraseña")
public class AuthController {

    private final AuthService authService;
    private final AuthCookieService cookies;

    @Operation(summary = "Obtener token CSRF",
            description = "Crea la cookie XSRF-TOKEN y devuelve un token para la cabecera X-XSRF-TOKEN. "
                    + "Llámalo al cargar el frontend si no puede leer la cookie.")
    @SecurityRequirements
    @GetMapping("/csrf")
    public CsrfTokenResponse csrf(CsrfToken token) {
        return new CsrfTokenResponse(token.getHeaderName(), token.getToken());
    }

    @Operation(summary = "Iniciar sesión",
            description = "Valida correo y contraseña y crea las cookies de sesión. Tras 5 intentos fallidos "
                    + "en 15 minutos, ese correo queda bloqueado 15 minutos.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada")
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas, cuenta sin confirmar o desactivada")
    @ApiResponse(responseCode = "429", description = "Demasiados intentos; ver Retry-After")
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthSessionResponse> login(@Valid @RequestBody LoginRequest request,
                                                     HttpServletRequest http) {
        return withSession(authService.login(request, ClientInfo.from(http)));
    }

    @Operation(summary = "Renovar sesión",
            description = "Usa la cookie de refresh para emitir un nuevo token de acceso. El refresh token "
                    + "cambia en cada renovación; si uno viejo se reutiliza, la sesión se cierra.")
    @ApiResponse(responseCode = "200", description = "Sesión renovada")
    @ApiResponse(responseCode = "401", description = "Sesión vencida, cerrada o inválida")
    @SecurityRequirements
    @PostMapping("/refresh")
    public ResponseEntity<AuthSessionResponse> refresh(HttpServletRequest http) {
        String refreshToken = cookies.readRefreshToken(http)
                .orElseThrow(() -> new UnauthenticatedException("No hay una sesión para renovar."));
        return withSession(authService.refresh(refreshToken));
    }

    @Operation(summary = "Cerrar sesión", description = "Cierra la sesión actual y borra las cookies.")
    @SecurityRequirements
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@Parameter(hidden = true) @AuthenticationPrincipal
                                                  AuthenticatedUser user, HttpServletRequest http) {
        authService.logout(user, cookies.readRefreshToken(http).orElse(null));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.clearAccessCookie().toString())
                .header(HttpHeaders.SET_COOKIE, cookies.clearRefreshCookie().toString())
                .body(new MessageResponse("Sesión cerrada."));
    }

    @Operation(summary = "Confirmar correo",
            description = "Recibe el `token` del enlace del correo (la página del frontend lo envía aquí), "
                    + "activa la cuenta y deja la sesión iniciada. Es POST para que los antivirus de correo "
                    + "que abren los enlaces no confirmen cuentas por su cuenta.")
    @ApiResponse(responseCode = "200", description = "Cuenta confirmada y sesión iniciada")
    @ApiResponse(responseCode = "400", description = "El enlace no es válido o ya fue usado")
    @ApiResponse(responseCode = "410", description = "El enlace venció; hay que pedir uno nuevo")
    @SecurityRequirements
    @PostMapping("/confirm")
    public ResponseEntity<AuthSessionResponse> confirm(@Valid @RequestBody ConfirmAccountRequest request,
                                                       HttpServletRequest http) {
        return withSession(authService.confirm(request, ClientInfo.from(http)));
    }

    @Operation(summary = "Aceptar invitación",
            description = "Para el personal y los clientes que registró un taller: fija la contraseña con el "
                    + "token del correo de invitación y deja la sesión iniciada.")
    @ApiResponse(responseCode = "200", description = "Cuenta activada y sesión iniciada")
    @ApiResponse(responseCode = "400", description = "Enlace no válido o contraseña débil")
    @ApiResponse(responseCode = "410", description = "El enlace venció; pide al taller que lo reenvíe")
    @SecurityRequirements
    @PostMapping("/activate")
    public ResponseEntity<AuthSessionResponse> activate(@Valid @RequestBody ActivateAccountRequest request,
                                                        HttpServletRequest http) {
        return withSession(authService.activate(request, ClientInfo.from(http)));
    }

    @Operation(summary = "Reenviar enlace de activación",
            description = "Reenvía la confirmación del correo o la invitación pendiente. Responde siempre igual, "
                    + "exista o no la cuenta. Máximo un correo por minuto.")
    @ApiResponse(responseCode = "202", description = "Si la cuenta está pendiente, se envió el correo")
    @SecurityRequirements
    @PostMapping("/resend-confirmation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse resendConfirmation(@Valid @RequestBody EmailRequest request) {
        authService.resendConfirmation(request);
        return new MessageResponse("Si tu cuenta está pendiente de activar, te enviamos un nuevo enlace.");
    }

    @Operation(summary = "Olvidé mi contraseña",
            description = "Envía un enlace para crear una nueva contraseña. Responde siempre igual, exista o no "
                    + "la cuenta.")
    @ApiResponse(responseCode = "202", description = "Si la cuenta existe, se envió el correo")
    @SecurityRequirements
    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse forgotPassword(@Valid @RequestBody EmailRequest request) {
        authService.forgotPassword(request);
        return new MessageResponse("Si el correo está registrado, te enviamos un enlace para crear una nueva contraseña.");
    }

    @Operation(summary = "Restablecer contraseña",
            description = "Fija la nueva contraseña con el token del correo y cierra todas las sesiones abiertas.")
    @ApiResponse(responseCode = "200", description = "Contraseña actualizada")
    @ApiResponse(responseCode = "400", description = "Enlace no válido o contraseña débil")
    @ApiResponse(responseCode = "410", description = "El enlace venció")
    @SecurityRequirements
    @PostMapping("/password/reset")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return new MessageResponse("Tu contraseña se actualizó. Ya puedes iniciar sesión.");
    }

    @Operation(summary = "Mi cuenta", description = "Usuario de la sesión actual, con su rol y perfil.")
    @GetMapping("/me")
    public CurrentUserResponse me(@CurrentUser AuthenticatedUser user) {
        return authService.me(user);
    }

    @Operation(summary = "Cambiar mi contraseña",
            description = "Exige la contraseña actual. Mantiene esta sesión y cierra las demás.")
    @ApiResponse(responseCode = "200", description = "Contraseña actualizada")
    @ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta o nueva contraseña débil")
    @PutMapping("/me/password")
    public MessageResponse changePassword(@CurrentUser AuthenticatedUser user,
                                          @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(user, request);
        return new MessageResponse("Tu contraseña se actualizó.");
    }

    private ResponseEntity<AuthSessionResponse> withSession(AuthResult result) {
        warnIfBrowserSwitchesAccount(result.body());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        cookies.accessCookie(result.accessToken(), result.accessMaxAge()).toString())
                .header(HttpHeaders.SET_COOKIE,
                        cookies.refreshCookie(result.refreshToken(), result.refreshMaxAge()).toString())
                .body(result.body());
    }

    /**
     * Las cookies son del navegador, no de la pestaña: si llega con la sesión de otra cuenta, esa sesión queda
     * reemplazada y las pestañas que la usaban empiezan a recibir 401/403 con los permisos de la cuenta nueva.
     */
    private static void warnIfBrowserSwitchesAccount(AuthSessionResponse next) {
        AuthenticatedUser previous = RequestLogContext.currentUser();
        if (previous != null && !previous.userId().equals(next.userId())) {
            log.warn("Este navegador cambia de cuenta: la sesión de [{}] se reemplaza por user={} {}. "
                            + "Las pestañas abiertas con la cuenta anterior usarán ahora la nueva "
                            + "(usa otra ventana privada o navegador para tener ambas).",
                    RequestLogContext.describe(previous), next.userId(), next.role());
        }
    }
}
