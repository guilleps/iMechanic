package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.order.enumeration.ItemStatus;

import java.time.Instant;

/** Tarea en la lista del mecánico (sin precios). */
public record MechanicTaskSummaryResponse(Long id, Long orderId, String orderCode, String plate,
                                          String vehicleName, String serviceName, ServiceCategory category,
                                          ItemStatus status, int progress, int totalSteps, long completedSteps,
                                          Instant createdAt, Instant startedAt, Instant completedAt) {
}
