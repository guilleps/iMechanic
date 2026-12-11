package com.imechanic.back_project.workshop.controller.request;

import com.imechanic.back_project.common.validation.ValidPassword;
import com.imechanic.back_project.common.validation.ValidPhone;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta de un taller nuevo junto con la cuenta de su administrador. */
public record WorkshopRegisterRequest(
        @NotBlank(message = "Ingresa el nombre del taller")
        @Size(max = 120, message = "El nombre del taller admite hasta 120 caracteres")
        @Schema(example = "Taller Rápido SAC")
        String workshopName,

        @Size(max = 20, message = "El RUC admite hasta 20 caracteres")
        @Schema(example = "20123456789")
        String taxId,

        @NotBlank(message = "Ingresa la dirección del taller")
        @Size(max = 200, message = "La dirección admite hasta 200 caracteres")
        String address,

        @NotBlank(message = "Ingresa el teléfono del taller")
        @ValidPhone
        @Schema(example = "+51 987654321")
        String workshopPhone,

        @NotBlank(message = "Ingresa tu nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa tu apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @NotBlank(message = "Ingresa tu correo")
        @Email(message = "Ingresa un correo válido")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        @Schema(example = "admin@taller.com")
        String email,

        @ValidPassword
        @Schema(example = "clave1234")
        String password
) {

    @Override
    public String toString() {
        return "WorkshopRegisterRequest[workshopName=" + workshopName + ", email=" + email + "]";
    }
}
