package com.imechanic.back_project.common.exception;

/** El recurso no existe o no pertenece a quien lo pide (HTTP 404: no revela recursos ajenos). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
