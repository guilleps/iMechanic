package com.imechanic.back_project.catalog.controller.request;

import jakarta.validation.constraints.NotNull;

public record ServiceStatusRequest(
        @NotNull(message = "Indica si el servicio queda activo")
        Boolean active
) {
}
