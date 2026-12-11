package com.imechanic.back_project.common.exception;

import lombok.Getter;

/** Enlace de un solo uso (confirmación, invitación, contraseña) inexistente o ya usado (400) o vencido (410). */
@Getter
public class InvalidAccountTokenException extends RuntimeException {

    private final boolean expired;

    private InvalidAccountTokenException(String message, boolean expired) {
        super(message);
        this.expired = expired;
    }

    public static InvalidAccountTokenException invalid() {
        return new InvalidAccountTokenException("El enlace no es válido o ya fue usado.", false);
    }

    public static InvalidAccountTokenException expired() {
        return new InvalidAccountTokenException("El enlace expiró. Solicita uno nuevo.", true);
    }
}
