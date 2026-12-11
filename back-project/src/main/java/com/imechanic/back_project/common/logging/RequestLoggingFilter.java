package com.imechanic.back_project.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Primer filtro de cada petición: le asigna un requestId y, al terminar, escribe una línea con el resultado:
 * <pre>GET /api/workshop/dashboard -> 403 (12 ms)</pre>
 * Corre antes que Spring Security, por eso también registra las peticiones que la seguridad rechaza.
 * Nivel según el resultado: 5xx ERROR, 4xx WARN (salvo 401, que es parte normal de renovar la sesión), resto INFO.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final Pattern VALID_REQUEST_ID = Pattern.compile("[A-Za-z0-9._-]{8,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = resolveRequestId(request.getHeader(REQUEST_ID_HEADER));
        RequestLogContext.setRequestId(requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);
        long start = System.nanoTime();
        Throwable failure = null;
        try {
            chain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException | Error e) {
            failure = e;
            throw e;
        } finally {
            long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            logCompletion(request, response, millis, failure);
            RequestLogContext.clear();
        }
    }

    private static void logCompletion(HttpServletRequest request, HttpServletResponse response, long millis,
                                      Throwable failure) {
        String target = RequestLogContext.describe(request);
        if (failure != null) {
            // Llegó hasta aquí sin pasar por GlobalExceptionHandler (por ejemplo, un error dentro de un filtro).
            log.error("{} -> excepción no controlada ({} ms)", target, millis, failure);
            return;
        }
        int status = response.getStatus();
        if (isNoise(request)) {
            log.debug("{} -> {} ({} ms)", target, status, millis);
        } else if (status >= 500) {
            log.error("{} -> {} ({} ms)", target, status, millis);
        } else if (status >= 400 && status != HttpServletResponse.SC_UNAUTHORIZED) {
            log.warn("{} -> {} ({} ms)", target, status, millis);
        } else {
            log.info("{} -> {} ({} ms)", target, status, millis);
        }
    }

    /** Health checks, fotos y preflight de CORS: solo en DEBUG para no tapar lo importante. */
    private static boolean isNoise(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return HttpMethod.OPTIONS.matches(request.getMethod())
                || uri.startsWith("/actuator/")
                || uri.startsWith("/media/");
    }

    /** Respeta el id que manda un proxy o el frontend si es razonable; si no, genera uno corto. */
    private static String resolveRequestId(String header) {
        if (header != null && VALID_REQUEST_ID.matcher(header).matches()) {
            return header;
        }
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
