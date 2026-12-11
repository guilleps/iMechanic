package com.imechanic.back_project.catalog.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ServiceOfferingResponse(Long id, String name, String description, ServiceCategory category,
                                      BigDecimal basePrice, boolean active, List<String> steps,
                                      Instant createdAt, Instant updatedAt) {
}
