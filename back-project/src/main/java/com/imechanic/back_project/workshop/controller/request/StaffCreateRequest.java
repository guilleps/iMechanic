package com.imechanic.back_project.workshop.controller.request;

import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.validation.ValidPhone;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Alta de personal: recibe un correo para crear su contraseña. */
public record StaffCreateRequest(
        @NotBlank(message = "Ingresa el nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa el apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @NotBlank(message = "Ingresa el correo")
        @Email(message = "Ingresa un correo válido")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        String email,

        @ValidPhone
        String phone,

        @NotNull(message = "Elige el rol")
        @Schema(allowableValues = {"RECEPTIONIST", "MECHANIC"})
        Role role
) {
}
