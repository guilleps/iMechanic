package com.imechanic.back_project.order.controller.request;

import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.time.LocalDate;

/**
 * Filtros opcionales del listado de órdenes del taller (null = sin filtrar).
 *
 * @param plate placa o parte de ella
 * @param from  creadas desde este día (inclusive, hora del negocio)
 * @param to    creadas hasta este día (inclusive, hora del negocio)
 */
public record OrderSearchCriteria(OrderStatus status, String plate, Long vehicleId, Long customerId, LocalDate from,
                                  LocalDate to) {
}
