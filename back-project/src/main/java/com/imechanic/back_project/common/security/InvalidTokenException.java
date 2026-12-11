package com.imechanic.back_project.common.security;

import org.springframework.security.core.AuthenticationException;

/** Token de acceso inválido, vencido o de una sesión cerrada. */
public class InvalidTokenException extends AuthenticationException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
