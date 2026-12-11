package com.imechanic.back_project.order.controller.request;

import com.imechanic.back_project.order.entity.ServiceOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Elige el vehículo")
        Long vehicleId,

        @Size(max = 1000, message = "La descripción admite hasta 1000 caracteres")
        @Schema(description = "Motivo de la visita o problema que reporta el cliente",
                example = "Ruido al frenar y cambio de aceite")
        String description,

        @Min(value = 0, message = "El kilometraje no puede ser negativo")
        @Max(value = 3_000_000, message = "Revisa el kilometraje")
        Integer mileage,

        @NotEmpty(message = "Agrega al menos un servicio")
        @Size(max = ServiceOrder.MAX_ITEMS, message = "Una orden admite hasta 20 servicios")
        List<@Valid @NotNull OrderItemRequest> items
) {
}
