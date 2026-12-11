package com.imechanic.back_project.order.controller.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateOrderRequest(
        @Size(max = 1000, message = "La descripción admite hasta 1000 caracteres")
        String description,

        @Min(value = 0, message = "El kilometraje no puede ser negativo")
        @Max(value = 3_000_000, message = "Revisa el kilometraje")
        Integer mileage
) {
}
