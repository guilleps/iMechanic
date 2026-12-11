package com.imechanic.back_project.order.controller.response;

import com.imechanic.back_project.catalog.controller.response.ServiceSummaryResponse;

import java.util.List;

public record MechanicProfileResponse(Long id, String firstName, String lastName, String email, String phone,
                                      String workshopName, List<ServiceSummaryResponse> specialties,
                                      long pendingTasks, long inProgressTasks, long completedTasks) {
}
