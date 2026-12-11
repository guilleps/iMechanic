package com.imechanic.back_project.workshop.controller.response;

import java.time.Instant;

public record WorkshopResponse(Long id, String name, String taxId, String address, String phone,
                               Instant createdAt) {
}
