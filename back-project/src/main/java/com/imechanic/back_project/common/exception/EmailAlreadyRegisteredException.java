package com.imechanic.back_project.common.exception;

/** Ya existe una cuenta con ese correo (HTTP 409). */
public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException() {
        super("Ese correo ya está registrado. Inicia sesión o recupera tu contraseña.");
    }
}
