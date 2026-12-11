package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.controller.response.AuthSessionResponse;

import java.time.Duration;

/**
 * Sesión iniciada: el cuerpo de la respuesta y los tokens que el controlador escribe en las cookies.
 * Los tokens nunca viajan en el cuerpo (el JavaScript del frontend no puede robarlos).
 */
public record AuthResult(AuthSessionResponse body, String accessToken, Duration accessMaxAge, String refreshToken,
                         Duration refreshMaxAge) {

    /** Los tokens son secretos: no se imprimen en logs. */
    @Override
    public String toString() {
        return "AuthResult[userId=" + body.userId() + "]";
    }
}
