package com.imechanic.back_project.order.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "Elige el servicio")
        Long serviceId,

        @Schema(description = "Mecánico que lo realizará. Vacío: se asigna al mecánico con esa especialidad "
                + "que tenga menos tareas abiertas.")
        Long mechanicId
) {
}
