package com.imechanic.back_project.order.controller.response;

import java.util.List;

/** Tablero de órdenes activas por columna. */
public record OrderBoardResponse(List<OrderSummaryResponse> open, List<OrderSummaryResponse> inProgress,
                                 List<OrderSummaryResponse> ready) {
}
