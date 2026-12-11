package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.enumeration.OrderStatus;

import java.util.List;

/** Órdenes vistas por el cliente: las suyas, en todos los talleres. */
public interface CustomerOrderService {

    PageResponse<OrderSummaryResponse> list(Long customerId, OrderStatus status, int page, int size);

    OrderDetailResponse get(Long customerId, Long orderId);

    List<OrderEventResponse> timeline(Long customerId, Long orderId);
}
