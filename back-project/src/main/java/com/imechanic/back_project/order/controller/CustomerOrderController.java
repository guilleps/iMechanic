package com.imechanic.back_project.order.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.service.CustomerOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/orders")
@RequiredArgsConstructor
@Tag(name = "Mis órdenes (cliente)", description = "Órdenes de tus vehículos en todos los talleres")
public class CustomerOrderController {

    private final CustomerOrderService orderService;

    @Operation(summary = "Listar mis órdenes", description = "De la más reciente a la más antigua.")
    @GetMapping
    public PageResponse<OrderSummaryResponse> list(@CurrentUser AuthenticatedUser user,
                                                   @RequestParam(required = false) OrderStatus status,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return orderService.list(user.customerId(), status, page, size);
    }

    @Operation(summary = "Ver una orden", description = "Avance de cada servicio, checklist, fotos y montos.")
    @GetMapping("/{orderId}")
    public OrderDetailResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId) {
        return orderService.get(user.customerId(), orderId);
    }

    @Operation(summary = "Historial de una orden")
    @GetMapping("/{orderId}/timeline")
    public List<OrderEventResponse> timeline(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId) {
        return orderService.timeline(user.customerId(), orderId);
    }
}
