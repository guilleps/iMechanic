package com.imechanic.back_project.customer.controller.request;

import com.imechanic.back_project.common.validation.ValidPhone;
import com.imechanic.back_project.customer.validation.ValidDocument;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cliente registrado por el taller. Si el correo o el documento ya pertenecen a un cliente de la plataforma,
 * se vincula ese cliente al taller en lugar de duplicarlo.
 */
public record CustomerCreateRequest(
        @NotBlank(message = "Ingresa el nombre")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String firstName,

        @NotBlank(message = "Ingresa el apellido")
        @Size(max = 60, message = "El apellido admite hasta 60 caracteres")
        String lastName,

        @Email(message = "Ingresa un correo válido")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        @Schema(description = "Opcional. Con correo, el cliente puede seguir sus órdenes en línea.")
        String email,

        @ValidDocument
        String documentNumber,

        @ValidPhone
        String phone,

        @Schema(description = "Enviar la invitación al portal (por defecto, sí si hay correo)")
        Boolean sendInvitation
) {

    public boolean shouldInvite() {
        return sendInvitation == null || sendInvitation;
    }
}
