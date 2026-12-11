package com.imechanic.back_project.dashboard.controller.response;

import com.imechanic.back_project.order.controller.response.MechanicOptionResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Indicadores del taller. Los montos son de órdenes entregadas; "hoy" y "este mes" usan la zona horaria del
 * negocio (app.time-zone).
 *
 * @param vehiclesInWorkshop vehículos con una orden activa
 * @param mechanics          mecánicos activos y sus tareas abiertas
 * @param recentOrders       últimas órdenes registradas
 */
public record DashboardResponse(long openOrders, long inProgressOrders, long readyOrders, long vehiclesInWorkshop,
                                long deliveredToday, BigDecimal revenueToday, long deliveredThisMonth,
                                BigDecimal revenueThisMonth, long customers, List<MechanicOptionResponse> mechanics,
                                List<OrderSummaryResponse> recentOrders) {
}
