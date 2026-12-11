package com.imechanic.back_project.customer.controller.response;

/** Cliente dentro de otras respuestas (vehículos, órdenes). */
public record CustomerSummaryResponse(Long id, String fullName, String documentNumber, String phone,
                                      String email) {
}
