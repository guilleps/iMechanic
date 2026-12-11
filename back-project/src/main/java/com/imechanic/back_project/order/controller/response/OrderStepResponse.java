package com.imechanic.back_project.order.controller.response;

import java.time.Instant;

public record OrderStepResponse(Long id, int position, String name, boolean completed, Instant completedAt) {
}
