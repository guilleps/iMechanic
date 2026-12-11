package com.imechanic.back_project.workshop.controller.request;

import com.imechanic.back_project.common.validation.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos personales editables. El correo y el rol no cambian (el correo es el usuario de acceso). */
public record StaffUpdateRequest(
        @NotBlank(message = "Ingresa el nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa el apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @ValidPhone
        String phone
) {
}
