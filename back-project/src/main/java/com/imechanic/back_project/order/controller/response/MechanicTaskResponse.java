package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.time.Instant;
import java.util.List;

/**
 * Tarea del mecánico con lo necesario para trabajar: vehículo, motivo de la visita, checklist y fotos
 * (las de recepción y las de esta tarea).
 */
public record MechanicTaskResponse(Long id, Long orderId, String orderCode, OrderStatus orderStatus,
                                   String orderDescription, Integer mileage, OrderVehicleInfo vehicle,
                                   String serviceName, ServiceCategory category, ItemStatus status, int progress,
                                   List<OrderStepResponse> steps, List<EvidenceResponse> evidences,
                                   Instant createdAt, Instant startedAt, Instant completedAt) {
}
