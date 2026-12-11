package com.imechanic.back_project.common.exception;

import com.imechanic.back_project.common.logging.RequestLogContext;
import com.imechanic.back_project.common.security.InvalidTokenException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authorization.AuthorityAuthorizationDecision;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.ExpressionAuthorizationDecision;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Respuestas de error en formato RFC 9457 (application/problem+json).
 * Los errores propios de Spring MVC los resuelve {@link ResponseEntityExceptionHandler}.
 *
 * Cada error deja una línea de log con la petición, quién la hizo (dueño de la cookie de sesión)
 * y el motivo real, aunque al usuario se le responda con un mensaje genérico:
 * <ul>
 *   <li>INFO: errores esperables del usuario (datos inválidos, no encontrado, sesión vencida...).</li>
 *   <li>WARN: algo que merece revisión (acceso denegado, CSRF, límites de uso, conflictos de datos).</li>
 *   <li>ERROR con stack trace: fallos del servidor.</li>
 * </ul>
 * Todas las respuestas llevan {@code requestId}: con él se encuentran sus líneas en los logs.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    static final String REQUEST_ID_PROPERTY = "requestId";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.info("404 en {}: {}", RequestLogContext.describe(request), ex.getMessage());
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ProblemDetail handleEmailRegistered(EmailAlreadyRegisteredException ex, HttpServletRequest request) {
        log.info("409 en {}: {}", RequestLogContext.describe(request), ex.getMessage());
        return problem(HttpStatus.CONFLICT, "Correo ya registrado", ex.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        log.info("409 regla de negocio en {}: {}", RequestLogContext.describe(request), ex.getMessage());
        return problem(HttpStatus.CONFLICT, "Operación no permitida", ex.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(InvalidRequestException ex, HttpServletRequest request) {
        log.info("400 en {}: {}", RequestLogContext.describe(request), ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "Datos inválidos", ex.getMessage());
    }

    /** Se lanza cuando una cuenta llama a algo de otro tipo de cuenta (por ejemplo, un cliente a algo del taller). */
    @ExceptionHandler(UnauthenticatedException.class)
    public ProblemDetail handleUnauthenticated(UnauthenticatedException ex, HttpServletRequest request) {
        log.warn("401 en {}: {} ({})", RequestLogContext.describe(request), ex.getMessage(),
                RequestLogContext.describeCurrentUser());
        return problem(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage());
    }

    /** Credenciales incorrectas, sesión inválida o petición protegida sin sesión. */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        String detail = switch (ex) {
            // Mismo mensaje exista o no el correo: no revela qué cuentas están registradas.
            case BadCredentialsException ignored -> "Correo o contraseña incorrectos.";
            case DisabledException ignored ->
                    "Confirma tu correo para iniciar sesión. Si no te llegó, solicita un nuevo enlace.";
            case LockedException ignored -> "Tu cuenta está desactivada. Comunícate con el administrador del taller.";
            case InvalidTokenException invalid -> invalid.getMessage();
            default -> "Debes iniciar sesión.";
        };
        // 401 es normal cuando vence el token de acceso (cada pocos minutos): el frontend renueva y reintenta.
        log.info("401 en {}: {}", RequestLogContext.describe(request), authenticationReason(ex));
        return problem(HttpStatus.UNAUTHORIZED, "No autenticado", detail);
    }

    @ExceptionHandler(InvalidAccountTokenException.class)
    public ProblemDetail handleInvalidAccountToken(InvalidAccountTokenException ex, HttpServletRequest request) {
        log.info("Enlace del correo rechazado en {}: {}", RequestLogContext.describe(request),
                ex.isExpired() ? "vencido" : "no existe o ya fue usado");
        return ex.isExpired()
                ? problem(HttpStatus.GONE, "Enlace vencido", ex.getMessage())
                : problem(HttpStatus.BAD_REQUEST, "Enlace no válido", ex.getMessage());
    }

    @ExceptionHandler(CsrfException.class)
    public ProblemDetail handleCsrf(CsrfException ex, HttpServletRequest request) {
        // El mensaje de Spring incluye el token recibido: solo se registra el tipo de fallo.
        log.warn("403 CSRF en {}: {} (el frontend debe pedir un token nuevo y reintentar)",
                RequestLogContext.describe(request), ex.getClass().getSimpleName());
        return problem(HttpStatus.FORBIDDEN, "Solicitud rechazada",
                "Falta el token CSRF o no es válido. Vuelve a cargar la página e inténtalo de nuevo.");
    }

    /**
     * Sesión válida, pero su rol no alcanza. Si el usuario del log no es el que se ve en pantalla, el navegador
     * cambió de cuenta en otra pestaña (las cookies son del navegador, no de la pestaña).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("403 Acceso denegado en {}: la sesión es de [{}] y se requiere {}",
                RequestLogContext.describe(request), RequestLogContext.describeCurrentUser(), requirement(ex));
        return problem(HttpStatus.FORBIDDEN, "Acceso denegado", "No tienes permiso para esta acción.");
    }

    /** Límite de uso superado (inicio de sesión o rate limiting por IP). */
    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ProblemDetail> handleTooManyRequests(TooManyRequestsException ex,
                                                               HttpServletRequest request) {
        log.warn("429 Límite superado en {} desde {}: reintentar en {}", RequestLogContext.describe(request),
                request.getRemoteAddr(), TooManyRequestsException.describe(ex.getRetryAfter()));
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1, ex.getRetryAfter().toSeconds())))
                .body(problem(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos", ex.getMessage()));
    }

    @ExceptionHandler(MediaStorageException.class)
    public ProblemDetail handleMediaStorage(MediaStorageException ex, HttpServletRequest request) {
        log.error("500 Error de almacenamiento de archivos en {}", RequestLogContext.describe(request), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error al guardar el archivo",
                "No se pudo procesar el archivo. Inténtalo de nuevo.");
    }

    /** Dos personas modificaron lo mismo a la vez: la segunda debe recargar y reintentar. */
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, PessimisticLockingFailureException.class})
    public ProblemDetail handleConcurrentUpdate(Exception ex, HttpServletRequest request) {
        log.warn("409 Conflicto de concurrencia en {}: {}", RequestLogContext.describe(request), ex.getMessage());
        return problem(HttpStatus.CONFLICT, "Conflicto de edición",
                "Otra persona modificó estos datos al mismo tiempo. Recarga e inténtalo de nuevo.");
    }

    /** Respaldo ante carreras: una restricción UNIQUE de la base de datos rechazó el registro. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("409 Violación de integridad en {}: {}", RequestLogContext.describe(request),
                ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Conflicto de datos",
                "La operación entra en conflicto con datos existentes.");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("500 Error no controlado en {} ({})", RequestLogContext.describe(request),
                RequestLogContext.describeCurrentUser(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "Ocurrió un error inesperado. Inténtalo de nuevo más tarde.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> errors.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));
        // Solo campos y mensajes de validación: nunca los valores enviados (pueden ser contraseñas).
        log.info("400 Validación fallida en {}: {}", describe(request), errors);
        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Datos inválidos", "Revisa los campos marcados.");
        body.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Errores propios de Spring MVC: ruta inexistente, método no permitido, JSON mal formado,
     * parámetro con tipo incorrecto, archivo demasiado grande...
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("{} en {}: {}", statusCode.value(), describe(request), ex.getClass().getSimpleName(), ex);
        } else {
            log.info("{} en {}: {} - {}", statusCode.value(), describe(request), ex.getClass().getSimpleName(),
                    abbreviate(ex.getMessage()));
        }
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, statusCode, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            addRequestId(problem);
        }
        return response;
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        addRequestId(problem);
        return problem;
    }

    private static void addRequestId(ProblemDetail problem) {
        String requestId = RequestLogContext.requestId();
        if (requestId != null) {
            problem.setProperty(REQUEST_ID_PROPERTY, requestId);
        }
    }

    /** Motivo técnico del 401 (el usuario recibe un mensaje más amable). */
    private static String authenticationReason(AuthenticationException ex) {
        return switch (ex) {
            case BadCredentialsException ignored -> "correo o contraseña incorrectos";
            case DisabledException ignored -> "cuenta sin confirmar";
            case LockedException ignored -> "cuenta desactivada";
            case InvalidTokenException invalid -> "token o sesión no válidos: " + invalid.getMessage();
            case InsufficientAuthenticationException ignored ->
                    "la petición no trae una sesión válida (sin cookie de acceso o ya venció)";
            default -> ex.getClass().getSimpleName() + ": " + ex.getMessage();
        };
    }

    /** Qué exigía la regla que negó el acceso: roles de la ruta o expresión de @PreAuthorize. */
    private static String requirement(AccessDeniedException ex) {
        AuthorizationResult result = ex instanceof AuthorizationDeniedException denied
                ? denied.getAuthorizationResult() : null;
        return switch (result) {
            case AuthorityAuthorizationDecision decision -> "rol " + decision.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(authority -> authority.replaceFirst("^ROLE_", ""))
                    .sorted()
                    .collect(Collectors.joining(" o "));
            case ExpressionAuthorizationDecision decision ->
                    "la regla " + decision.getExpression().getExpressionString();
            case null -> "un permiso que no tiene (" + ex.getMessage() + ")";
            default -> "una regla que no se cumple (ruta cerrada o " + result + ")";
        };
    }

    private static String describe(WebRequest request) {
        return request instanceof ServletWebRequest servlet
                ? RequestLogContext.describe(servlet.getRequest())
                : request.getDescription(false);
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}
