package com.imechanic.back_project.vehicle.entity;

import com.imechanic.back_project.vehicle.enumeration.VehicleType;

/**
 * Datos descriptivos de un vehículo ya resueltos contra el catálogo.
 *
 * @param catalogModel modelo del catálogo; null si se escribió a mano
 */
public record VehicleDescription(VehicleModel catalogModel, String brand, String model, Integer year, String color,
                                 VehicleType type) {
}
