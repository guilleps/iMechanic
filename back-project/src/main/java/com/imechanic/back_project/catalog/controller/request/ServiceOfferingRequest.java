package com.imechanic.back_project.catalog.controller.request;

import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ServiceOfferingRequest(
        @NotBlank(message = "Ingresa el nombre del servicio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        @Schema(example = "Cambio de aceite y filtro")
        String name,

        @Size(max = 500, message = "La descripción admite hasta 500 caracteres")
        String description,

        @NotNull(message = "Elige la categoría")
        ServiceCategory category,

        @NotNull(message = "Ingresa el precio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 2 decimales")
        @Schema(example = "120.00")
        BigDecimal basePrice,

        @Size(max = ServiceOffering.MAX_STEPS, message = "El checklist admite hasta 30 pasos")
        @Schema(description = "Checklist opcional, en orden. Vacío: la tarea se inicia y se termina sin pasos.",
                example = "[\"Drenaje del aceite usado\", \"Reemplazo del filtro\", \"Llenado con aceite nuevo\"]")
        List<@NotBlank(message = "Los pasos no pueden estar vacíos")
             @Size(max = 150, message = "Cada paso admite hasta 150 caracteres") String> steps
) {
}
