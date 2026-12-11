package com.imechanic.back_project.common.exception;

/** La operación necesita una sesión iniciada (HTTP 401). */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException(String message) {
        super(message);
    }
}
