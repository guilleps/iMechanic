package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.request.CreateOrderRequest;
import com.imechanic.back_project.order.controller.request.OrderItemRequest;
import com.imechanic.back_project.order.controller.request.OrderSearchCriteria;
import com.imechanic.back_project.order.controller.request.UpdateOrderRequest;
import com.imechanic.back_project.order.controller.response.MechanicOptionResponse;
import com.imechanic.back_project.order.controller.response.OrderBoardResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;

import java.util.List;

/** Órdenes vistas por el personal de recepción (administrador y atención). */
public interface OrderService {

    /** Abre una orden para un vehículo; si su propietario no era cliente del taller, queda vinculado. */
    OrderDetailResponse create(AuthenticatedUser staff, CreateOrderRequest request);

    PageResponse<OrderSummaryResponse> search(Long workshopId, OrderSearchCriteria criteria, int page, int size);

    /** Órdenes activas por columna (abiertas, en progreso, listas). */
    OrderBoardResponse board(Long workshopId);

    OrderDetailResponse get(Long workshopId, Long orderId);

    List<OrderEventResponse> timeline(Long workshopId, Long orderId);

    OrderDetailResponse update(AuthenticatedUser staff, Long orderId, UpdateOrderRequest request);

    OrderDetailResponse addItem(AuthenticatedUser staff, Long orderId, OrderItemRequest request);

    /** Solo servicios que aún no empezaron. */
    OrderDetailResponse removeItem(AuthenticatedUser staff, Long orderId, Long itemId);

    OrderDetailResponse assignMechanic(AuthenticatedUser staff, Long orderId, Long itemId, Long mechanicId);

    OrderDetailResponse deliver(AuthenticatedUser staff, Long orderId);

    OrderDetailResponse cancel(AuthenticatedUser staff, Long orderId, String reason);

    /** Mecánicos que se pueden asignar (con la especialidad, si se indica el servicio) y su carga. */
    List<MechanicOptionResponse> mechanicOptions(Long workshopId, Long serviceId);
}
