package com.imechanic.back_project.customer.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record CustomerInvitationRequest(
        @Email(message = "Ingresa un correo válido")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        @Schema(description = "Obligatorio si el cliente no tiene correo. Si ya tiene una invitación pendiente, "
                + "un correo distinto la corrige y la envía a la nueva dirección.")
        String email
) {
}
