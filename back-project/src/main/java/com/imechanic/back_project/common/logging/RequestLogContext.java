package com.imechanic.back_project.common.logging;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Datos de la petición en curso que acompañan a cada línea de log (MDC de SLF4J).
 * El patrón de logging.pattern.correlation los imprime en todas las líneas:
 * <pre>[req=4f1c2a9b user=12 CUSTOMER]</pre>
 * Así, todo lo que ocurrió en una misma petición se encuentra buscando su requestId,
 * que también viaja en la cabecera X-Request-Id y en el cuerpo de las respuestas de error.
 */
public final class RequestLogContext {

    public static final String REQUEST_ID = "requestId";
    public static final String USER = "user";

    private RequestLogContext() {
    }

    public static void setRequestId(String requestId) {
        MDC.put(REQUEST_ID, requestId);
    }

    public static String requestId() {
        return MDC.get(REQUEST_ID);
    }

    /** Lo llama el filtro de la cookie de acceso cuando autentica la petición. */
    public static void setUser(AuthenticatedUser user) {
        MDC.put(USER, describe(user));
    }

    public static void clear() {
        MDC.clear();
    }

    /** "user=12 WORKSHOP_ADMIN taller=3": quién llama según la cookie de sesión que envió el navegador. */
    public static String describe(AuthenticatedUser user) {
        if (user == null) {
            return "anon";
        }
        String text = "user=" + user.userId() + " " + user.role();
        return user.role().isStaff() ? text + " taller=" + workshopOrNone(user) : text;
    }

    /** Usuario autenticado de la petición en curso (null si es anónima). */
    public static AuthenticatedUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user
                ? user : null;
    }

    public static String describeCurrentUser() {
        return describe(currentUser());
    }

    /** "GET /api/workshop/dashboard" (sin la query: puede traer datos que no deben quedar en los logs). */
    public static String describe(HttpServletRequest request) {
        return request.getMethod() + " " + request.getRequestURI();
    }

    /** El accesor workshopId() lanza excepción si falta el taller; aquí solo se quiere mostrar. */
    private static Object workshopOrNone(AuthenticatedUser user) {
        try {
            return user.workshopId();
        } catch (RuntimeException e) {
            return "-";
        }
    }
}
