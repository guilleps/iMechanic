package com.imechanic.back_project.order.controller.response;

/** Datos del taller para mostrar o imprimir la orden. */
public record OrderWorkshopInfo(Long id, String name, String taxId, String address, String phone) {
}
