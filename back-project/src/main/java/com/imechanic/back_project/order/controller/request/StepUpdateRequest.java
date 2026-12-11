package com.imechanic.back_project.order.controller.request;

import jakarta.validation.constraints.NotNull;

public record StepUpdateRequest(
        @NotNull(message = "Indica si el paso quedó hecho")
        Boolean completed
) {
}
