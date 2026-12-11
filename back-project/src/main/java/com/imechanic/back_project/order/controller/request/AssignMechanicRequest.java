package com.imechanic.back_project.order.controller.request;

import jakarta.validation.constraints.NotNull;

public record AssignMechanicRequest(
        @NotNull(message = "Elige el mecánico")
        Long mechanicId
) {
}
