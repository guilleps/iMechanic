package com.imechanic.back_project.common.security;

import com.imechanic.back_project.common.logging.RequestLogContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Lee el token de acceso de su cookie HttpOnly y, si es válido y su sesión sigue abierta, autentica la petición.
 * Un token inválido no corta la cadena: los endpoints públicos siguen funcionando y los protegidos
 * responden 401 con el motivo (ver {@link RestAuthenticationEntryPoint}).
 *
 * No se registra como @Component para que el contenedor no lo agregue dos veces.
 */
public class AccessTokenCookieFilter extends OncePerRequestFilter {

    static final String ERROR_ATTRIBUTE = AccessTokenCookieFilter.class.getName() + ".error";

    private final TokenService tokenService;
    private final SessionValidator sessionValidator;
    private final AuthCookieService cookieService;
    private final WebAuthenticationDetailsSource detailsSource = new WebAuthenticationDetailsSource();

    public AccessTokenCookieFilter(TokenService tokenService, SessionValidator sessionValidator,
                                   AuthCookieService cookieService) {
        this.tokenService = tokenService;
        this.sessionValidator = sessionValidator;
        this.cookieService = cookieService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        cookieService.readAccessToken(request).ifPresent(token -> authenticate(request, token));
        chain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, String token) {
        try {
            AuthenticatedUser user = tokenService.verify(token);
            if (!sessionValidator.isActive(user.sessionId(), user.userId())) {
                throw new InvalidTokenException("Tu sesión fue cerrada. Inicia sesión de nuevo.");
            }
            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(user, null, user.authorities());
            authentication.setDetails(detailsSource.buildDetails(request));

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            // Desde aquí cada línea de log de la petición muestra quién es el dueño de la cookie.
            RequestLogContext.setUser(user);
        } catch (InvalidTokenException e) {
            SecurityContextHolder.clearContext();
            request.setAttribute(ERROR_ATTRIBUTE, e);
        }
    }
}
