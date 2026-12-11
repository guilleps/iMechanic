package com.imechanic.back_project.order.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelOrderRequest(
        @NotBlank(message = "Indica el motivo de la cancelación")
        @Size(max = 500, message = "El motivo admite hasta 500 caracteres")
        String reason
) {
}
