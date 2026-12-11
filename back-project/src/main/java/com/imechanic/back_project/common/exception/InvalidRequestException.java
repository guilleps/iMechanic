package com.imechanic.back_project.common.exception;

/** Datos que pasan la validación de formato pero no tienen sentido para el negocio (HTTP 400). */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
