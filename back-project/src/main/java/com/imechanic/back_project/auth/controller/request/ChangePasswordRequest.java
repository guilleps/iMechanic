package com.imechanic.back_project.auth.controller.request;

import com.imechanic.back_project.common.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Ingresa tu contraseña actual")
        @Size(max = 72, message = "La contraseña no debe superar los 72 caracteres")
        String currentPassword,

        @ValidPassword
        String newPassword
) {

    @Override
    public String toString() {
        return "ChangePasswordRequest[]";
    }
}
