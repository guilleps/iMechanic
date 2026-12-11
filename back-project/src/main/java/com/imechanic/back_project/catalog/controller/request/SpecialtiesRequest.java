package com.imechanic.back_project.catalog.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record SpecialtiesRequest(
        @NotNull(message = "Indica los servicios")
        @Size(max = 200, message = "Demasiados servicios")
        @Schema(description = "Todos los servicios que el mecánico sabe realizar (reemplaza la lista anterior)")
        Set<@NotNull Long> serviceIds
) {
}
