package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.vehicle.enumeration.VehicleType;

public record OrderVehicleInfo(Long id, String plate, String brand, String model, Integer year, String color,
                               VehicleType type) {
}
