package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.order.enumeration.ItemStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * @param price    precio base del servicio al agregarse a la orden
 * @param progress avance de 0 a 100
 */
public record OrderItemResponse(Long id, Long serviceId, String serviceName, ServiceCategory category,
                                BigDecimal price, ItemStatus status, int progress, PersonRef mechanic,
                                List<OrderStepResponse> steps, Instant startedAt, Instant completedAt) {
}
