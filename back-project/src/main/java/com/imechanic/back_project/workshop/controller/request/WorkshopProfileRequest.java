package com.imechanic.back_project.workshop.controller.request;

import com.imechanic.back_project.common.validation.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkshopProfileRequest(
        @NotBlank(message = "Ingresa el nombre del taller")
        @Size(max = 120, message = "El nombre del taller admite hasta 120 caracteres")
        String name,

        @Size(max = 20, message = "El RUC admite hasta 20 caracteres")
        String taxId,

        @NotBlank(message = "Ingresa la dirección del taller")
        @Size(max = 200, message = "La dirección admite hasta 200 caracteres")
        String address,

        @NotBlank(message = "Ingresa el teléfono del taller")
        @ValidPhone
        String phone
) {
}
