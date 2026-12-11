package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(Long id, String code, OrderStatus status, int progress, String workshopName,
                                   String plate, String vehicleName, String customerName, int itemCount,
                                   BigDecimal totalAmount, Instant createdAt, Instant readyAt,
                                   Instant deliveredAt) {
}
