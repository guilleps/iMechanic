package com.imechanic.back_project.common.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.function.Supplier;

/**
 * CSRF para un frontend SPA. La cabecera X-XSRF-TOKEN acepta:
 * <ul>
 *   <li>el valor de la cookie XSRF-TOKEN (lo que hacen Axios, Angular y Swagger UI), o</li>
 *   <li>el valor enmascarado que devuelve GET /api/auth/csrf (útil si el frontend está en otro subdominio
 *       y no puede leer la cookie).</li>
 * </ul>
 * La cookie se crea en la primera respuesta, así el frontend siempre la tiene disponible.
 */
public final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final XorCsrfTokenRequestAttributeHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        // Valor enmascarado (protección BREACH) para quien lo lea del request
        xor.handle(request, response, csrfToken);
        // Carga el token ya: si no existía, se escribe la cookie en esta respuesta
        csrfToken.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        String header = request.getHeader(csrfToken.getHeaderName());
        if (StringUtils.hasText(header) && constantTimeEquals(header, csrfToken.getToken())) {
            return header;
        }
        return xor.resolveCsrfTokenValue(request, csrfToken);
    }

    private static boolean constantTimeEquals(String a, String b) {
        return b != null && MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
