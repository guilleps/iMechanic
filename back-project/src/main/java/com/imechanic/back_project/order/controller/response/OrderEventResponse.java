package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.order.enumeration.OrderEventType;

import java.time.Instant;

public record OrderEventResponse(Long id, OrderEventType type, String message, String actorName, Long itemId,
                                 Instant createdAt) {
}
