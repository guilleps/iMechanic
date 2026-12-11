package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.customer.controller.response.CustomerSummaryResponse;
import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Orden completa: sirve también como comprobante para imprimir. */
public record OrderDetailResponse(Long id, String code, OrderStatus status, int progress, String description,
                                  Integer mileage, BigDecimal totalAmount, OrderWorkshopInfo workshop,
                                  OrderVehicleInfo vehicle, CustomerSummaryResponse customer, PersonRef createdBy,
                                  List<OrderItemResponse> items, List<EvidenceResponse> evidences,
                                  Instant createdAt, Instant readyAt, Instant deliveredAt, Instant cancelledAt,
                                  String cancelReason) {
}
