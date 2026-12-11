package com.imechanic.back_project.auth.controller.response;

/** Registro recibido: falta confirmar el correo para poder iniciar sesión. */
public record RegisterResponse(String message, String email) {

    public static RegisterResponse pendingConfirmation(String email) {
        return new RegisterResponse(
                "Te enviamos un correo para confirmar tu cuenta. Revisa tu bandeja de entrada.", email);
    }
}
