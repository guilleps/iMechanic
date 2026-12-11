package com.imechanic.back_project.vehicle.controller.request;

import jakarta.validation.constraints.NotNull;

public record TransferVehicleRequest(
        @NotNull(message = "Elige el nuevo propietario")
        Long customerId
) {
}
