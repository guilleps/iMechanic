package com.imechanic.back_project.vehicle.controller.request;

import com.imechanic.back_project.vehicle.enumeration.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Marca y modelo: elegir {@code modelId} del catálogo, o escribir {@code brand} y {@code model}. */
public record VehicleRequest(
        @NotBlank(message = "Ingresa la placa")
        @Pattern(regexp = "^[A-Za-z0-9 -]{4,12}$", message = "Ingresa una placa válida (letras, números y guion)")
        @Schema(example = "ABC-123")
        String plate,

        @Schema(description = "Modelo del catálogo (/api/vehicle-catalog)")
        Long modelId,

        @Size(max = 60, message = "La marca admite hasta 60 caracteres")
        @Schema(description = "Solo si el modelo no está en el catálogo", example = "Toyota")
        String brand,

        @Size(max = 60, message = "El modelo admite hasta 60 caracteres")
        @Schema(description = "Solo si el modelo no está en el catálogo", example = "Yaris")
        String model,

        @Min(value = 1950, message = "Ingresa un año válido")
        @Max(value = 2100, message = "Ingresa un año válido")
        Integer year,

        @Size(max = 30, message = "El color admite hasta 30 caracteres")
        String color,

        @NotNull(message = "Elige el tipo de vehículo")
        VehicleType type
) {
}
