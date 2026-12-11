package com.imechanic.back_project.customer.controller.request;

import com.imechanic.back_project.common.validation.ValidPhone;
import com.imechanic.back_project.customer.validation.ValidDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerUpdateRequest(
        @NotBlank(message = "Ingresa el nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa el apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @ValidDocument
        String documentNumber,

        @ValidPhone
        String phone
) {
}
