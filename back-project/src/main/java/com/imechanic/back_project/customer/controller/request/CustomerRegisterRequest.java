package com.imechanic.back_project.customer.controller.request;

import com.imechanic.back_project.common.validation.ValidPassword;
import com.imechanic.back_project.common.validation.ValidPhone;
import com.imechanic.back_project.customer.validation.ValidDocument;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registro propio de un cliente para seguir sus vehículos y órdenes. */
public record CustomerRegisterRequest(
        @NotBlank(message = "Ingresa tu nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa tu apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @NotBlank(message = "Ingresa tu correo")
        @Email(message = "Ingresa un correo válido")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        @Schema(example = "cliente@correo.com")
        String email,

        @ValidPassword
        @Schema(example = "clave1234")
        String password,

        @ValidPhone
        String phone,

        @ValidDocument
        String documentNumber
) {

    @Override
    public String toString() {
        return "CustomerRegisterRequest[email=" + email + "]";
    }
}
