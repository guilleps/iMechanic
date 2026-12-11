package com.imechanic.back_project.auth.controller.request;

import com.imechanic.back_project.common.validation.ValidPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Falta el token del enlace")
        @Size(max = 100, message = "El token no es válido")
        String token,

        @ValidPassword
        @Schema(example = "nueva1234")
        String password
) {

    @Override
    public String toString() {
        return "ResetPasswordRequest[]";
    }
}
