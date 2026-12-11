package com.imechanic.back_project.auth.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;

/** Navegador e IP desde donde se abre una sesión (se guardan para que el usuario reconozca sus sesiones). */
public record ClientInfo(String userAgent, String ipAddress) {

    private static final int MAX_USER_AGENT = 255;

    public static ClientInfo from(HttpServletRequest request) {
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        if (userAgent != null && userAgent.length() > MAX_USER_AGENT) {
            userAgent = userAgent.substring(0, MAX_USER_AGENT);
        }
        return new ClientInfo(userAgent, request.getRemoteAddr());
    }
}
