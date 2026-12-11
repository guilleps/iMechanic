package com.imechanic.back_project.auth.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Token del enlace del correo de confirmación. */
public record ConfirmAccountRequest(
        @NotBlank(message = "Falta el token del enlace")
        @Size(max = 100, message = "El token no es válido")
        String token
) {

    @Override
    public String toString() {
        return "ConfirmAccountRequest[]";
    }
}
