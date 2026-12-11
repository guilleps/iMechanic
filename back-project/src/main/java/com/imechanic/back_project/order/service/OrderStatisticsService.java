package com.imechanic.back_project.order.service;

import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/** Cifras de las órdenes de un taller para los indicadores. */
public interface OrderStatisticsService {

    Map<OrderStatus, Long> countByStatus(Long workshopId);

    /** Vehículos con una orden activa (abierta, en progreso o lista). */
    long countVehiclesInWorkshop(Long workshopId);

    /** Órdenes entregadas en [from, to) y su monto total. */
    DeliveredTotals delivered(Long workshopId, Instant from, Instant to);

    record DeliveredTotals(long orders, BigDecimal revenue) {
    }
}
