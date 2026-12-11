package com.imechanic.back_project.vehicle.controller.response;

import com.imechanic.back_project.customer.controller.response.CustomerSummaryResponse;
import com.imechanic.back_project.vehicle.enumeration.VehicleType;

import java.time.Instant;

/**
 * @param modelId modelo del catálogo; null si marca y modelo se escribieron a mano
 * @param active  false si el propietario lo retiró de su garaje
 */
public record VehicleResponse(Long id, String plate, String brand, String model, Long modelId, Integer year,
                              String color, VehicleType type, boolean active, CustomerSummaryResponse owner,
                              Instant createdAt) {
}
