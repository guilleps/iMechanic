package com.imechanic.back_project.order.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.request.AssignMechanicRequest;
import com.imechanic.back_project.order.controller.request.CancelOrderRequest;
import com.imechanic.back_project.order.controller.request.CreateOrderRequest;
import com.imechanic.back_project.order.controller.request.OrderItemRequest;
import com.imechanic.back_project.order.controller.request.OrderSearchCriteria;
import com.imechanic.back_project.order.controller.request.UpdateOrderRequest;
import com.imechanic.back_project.order.controller.response.EvidenceResponse;
import com.imechanic.back_project.order.controller.response.MechanicOptionResponse;
import com.imechanic.back_project.order.controller.response.OrderBoardResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.service.EvidenceService;
import com.imechanic.back_project.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workshop")
@RequiredArgsConstructor
@Tag(name = "Órdenes (taller)", description = "Recepción y seguimiento de órdenes: administrador y personal de atención")
public class WorkshopOrderController {

    private final OrderService orderService;
    private final EvidenceService evidenceService;

    @Operation(summary = "Abrir una orden",
            description = "Para un vehículo sin otra orden en curso en el taller. Cada servicio guarda su precio "
                    + "y checklist actuales. Sin mecánico indicado, se asigna al especialista con menos tareas.")
    @ApiResponse(responseCode = "201", description = "Orden creada")
    @ApiResponse(responseCode = "409", description = "El vehículo ya tiene una orden en curso, servicio inactivo "
            + "o mecánico sin la especialidad")
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDetailResponse create(@CurrentUser AuthenticatedUser user,
                                      @Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(user, request);
    }

    @Operation(summary = "Buscar órdenes", description = "De la más reciente a la más antigua.")
    @GetMapping("/orders")
    public PageResponse<OrderSummaryResponse> search(
            @CurrentUser AuthenticatedUser user,
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Placa o parte de ella") @RequestParam(required = false) String plate,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long customerId,
            @Parameter(description = "Creadas desde (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Creadas hasta, inclusive (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orderService.search(user.workshopId(),
                new OrderSearchCriteria(status, plate, vehicleId, customerId, from, to), page, size);
    }

    @Operation(summary = "Tablero de órdenes activas", description = "Columnas: abiertas, en progreso y listas.")
    @GetMapping("/orders/board")
    public OrderBoardResponse board(@CurrentUser AuthenticatedUser user) {
        return orderService.board(user.workshopId());
    }

    @Operation(summary = "Ver una orden", description = "Incluye servicios, checklist, fotos y datos para imprimir.")
    @GetMapping("/orders/{orderId}")
    public OrderDetailResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId) {
        return orderService.get(user.workshopId(), orderId);
    }

    @Operation(summary = "Historial de la orden")
    @GetMapping("/orders/{orderId}/timeline")
    public List<OrderEventResponse> timeline(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId) {
        return orderService.timeline(user.workshopId(), orderId);
    }

    @Operation(summary = "Editar motivo de la visita y kilometraje")
    @PatchMapping("/orders/{orderId}")
    public OrderDetailResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                      @Valid @RequestBody UpdateOrderRequest request) {
        return orderService.update(user, orderId, request);
    }

    @Operation(summary = "Agregar un servicio", description = "Una orden lista vuelve a quedar en progreso.")
    @PostMapping("/orders/{orderId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDetailResponse addItem(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                       @Valid @RequestBody OrderItemRequest request) {
        return orderService.addItem(user, orderId, request);
    }

    @Operation(summary = "Quitar un servicio", description = "Solo si aún no empezó y no es el único.")
    @DeleteMapping("/orders/{orderId}/items/{itemId}")
    public OrderDetailResponse removeItem(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                          @PathVariable Long itemId) {
        return orderService.removeItem(user, orderId, itemId);
    }

    @Operation(summary = "Reasignar el mecánico de un servicio",
            description = "El nuevo mecánico debe tener la especialidad. No aplica a servicios terminados.")
    @PutMapping("/orders/{orderId}/items/{itemId}/mechanic")
    public OrderDetailResponse assignMechanic(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                              @PathVariable Long itemId,
                                              @Valid @RequestBody AssignMechanicRequest request) {
        return orderService.assignMechanic(user, orderId, itemId, request.mechanicId());
    }

    @Operation(summary = "Entregar el vehículo", description = "Solo con la orden lista.")
    @PostMapping("/orders/{orderId}/deliver")
    public OrderDetailResponse deliver(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId) {
        return orderService.deliver(user, orderId);
    }

    @Operation(summary = "Cancelar la orden", description = "Solo si ningún servicio ha empezado.")
    @PostMapping("/orders/{orderId}/cancel")
    public OrderDetailResponse cancel(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                      @Valid @RequestBody CancelOrderRequest request) {
        return orderService.cancel(user, orderId, request.reason());
    }

    @Operation(summary = "Subir una foto de recepción o entrega",
            description = "JPEG, PNG o WEBP de hasta 10 MB; hasta 40 fotos por orden.")
    @PostMapping(value = "/orders/{orderId}/evidences", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EvidenceResponse addEvidence(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                                        @RequestPart("file") MultipartFile file,
                                        @RequestParam(required = false) String description) {
        return evidenceService.addToOrder(user, orderId, file, description);
    }

    @Operation(summary = "Borrar una foto de la orden")
    @DeleteMapping("/orders/{orderId}/evidences/{evidenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvidence(@CurrentUser AuthenticatedUser user, @PathVariable Long orderId,
                               @PathVariable Long evidenceId) {
        evidenceService.deleteFromOrder(user, orderId, evidenceId);
    }

    @Operation(summary = "Mecánicos para asignar",
            description = "Activos y, si se indica el servicio, con esa especialidad; con su número de tareas "
                    + "abiertas.")
    @GetMapping("/mechanics")
    public List<MechanicOptionResponse> mechanics(@CurrentUser AuthenticatedUser user,
                                                  @RequestParam(required = false) Long serviceId) {
        return orderService.mechanicOptions(user.workshopId(), serviceId);
    }
}
