package com.imechanic.back_project.order.controller.response;

import java.time.Instant;

/**
 * @param itemId servicio en el que se tomó; null si es de recepción
 */
public record EvidenceResponse(Long id, Long itemId, String url, String contentType, String description,
                               PersonRef uploadedBy, Instant createdAt) {
}
