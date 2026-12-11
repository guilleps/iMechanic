package com.imechanic.back_project.common.exception;

import java.time.Duration;

/** Demasiados intentos de inicio de sesión fallidos con el mismo correo (HTTP 429). */
public class TooManyLoginAttemptsException extends TooManyRequestsException {

    public TooManyLoginAttemptsException(Duration retryAfter) {
        super("Demasiados intentos fallidos. Inténtalo de nuevo en " + describe(retryAfter) + ".", retryAfter);
    }
}
