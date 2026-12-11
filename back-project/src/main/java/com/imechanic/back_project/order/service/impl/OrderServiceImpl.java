package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.service.ServiceOfferingService;
import com.imechanic.back_project.common.config.AppProperties;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.common.web.Pagination;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.customer.service.CustomerService;
import com.imechanic.back_project.order.controller.request.CreateOrderRequest;
import com.imechanic.back_project.order.controller.request.OrderItemRequest;
import com.imechanic.back_project.order.controller.request.OrderSearchCriteria;
import com.imechanic.back_project.order.controller.request.UpdateOrderRequest;
import com.imechanic.back_project.order.controller.response.MechanicOptionResponse;
import com.imechanic.back_project.order.controller.response.OrderBoardResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.OrderEventType;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.mapper.OrderMapper;
import com.imechanic.back_project.order.repository.EvidenceRepository;
import com.imechanic.back_project.order.repository.OrderEventRepository;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import com.imechanic.back_project.order.service.MechanicAssignment;
import com.imechanic.back_project.order.service.OrderLocks;
import com.imechanic.back_project.order.service.OrderService;
import com.imechanic.back_project.order.service.OrderTimeline;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.vehicle.service.VehicleService;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.service.StaffService;
import com.imechanic.back_project.workshop.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    static final List<OrderStatus> ACTIVE_STATUSES = List.of(OrderStatus.OPEN, OrderStatus.IN_PROGRESS,
            OrderStatus.READY);

    private final ServiceOrderRepository orderRepository;
    private final EvidenceRepository evidenceRepository;
    private final OrderEventRepository eventRepository;
    private final WorkshopService workshopService;
    private final StaffService staffService;
    private final VehicleService vehicleService;
    private final CustomerService customerService;
    private final ServiceOfferingService serviceOfferingService;
    private final MechanicAssignment mechanicAssignment;
    private final OrderLocks locks;
    private final OrderTimeline orderTimeline;
    private final OrderMapper mapper;
    private final AppProperties appProperties;
    private final Clock clock;

    @Override
    @Transactional
    public OrderDetailResponse create(AuthenticatedUser staff, CreateOrderRequest request) {
        Long workshopId = staff.workshopId();
        StaffMember actor = actor(staff);
        ensureDistinctServices(request.items());
        Vehicle vehicle = vehicleService.getEntity(request.vehicleId());
        if (!vehicle.isActive()) {
            throw new BusinessRuleException("El propietario retiró este vehículo de su cuenta. Regístralo de nuevo "
                    + "a nombre de su propietario actual.");
        }

        // Bloquea el taller: las órdenes del taller se crean de una en una (correlativo y control de duplicados)
        int number = workshopService.takeNextOrderNumber(workshopId);
        orderRepository.findFirstByWorkshopIdAndVehicleIdAndStatusIn(workshopId, vehicle.getId(), ACTIVE_STATUSES)
                .ifPresent(existing -> {
                    throw new BusinessRuleException("El vehículo ya tiene una orden en curso: "
                            + existing.getCode() + ".");
                });

        Customer owner = vehicle.getOwner();
        customerService.link(workshopId, owner);
        ServiceOrder order = ServiceOrder.open(workshopService.getEntity(workshopId), number, vehicle, owner, actor,
                Texts.trimToNull(request.description()), request.mileage());
        Instant now = clock.instant();
        MechanicAssignment.Picker picker = mechanicAssignment.picker(workshopId);
        for (OrderItemRequest itemRequest : request.items()) {
            ServiceOffering service = activeService(workshopId, itemRequest.serviceId());
            order.addItem(service, picker.resolve(service, itemRequest.mechanicId()), now);
        }
        orderRepository.save(order);
        orderTimeline.record(order, null, OrderEventType.CREATED,
                "Orden registrada con " + order.getItems().size() + " servicio(s)", actor.getFullName());
        return mapper.toDetail(order, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> search(Long workshopId, OrderSearchCriteria criteria, int page,
                                                     int size) {
        ZoneId zone = appProperties.timeZone();
        Instant from = criteria.from() == null ? null : criteria.from().atStartOfDay(zone).toInstant();
        Instant to = criteria.to() == null ? null : criteria.to().plusDays(1).atStartOfDay(zone).toInstant();
        if (from != null && to != null && !from.isBefore(to)) {
            throw new InvalidRequestException("La fecha inicial debe ser anterior o igual a la final.");
        }
        String platePattern = Texts.likePattern(Texts.normalizePlate(criteria.plate()));
        return PageResponse.of(orderRepository.search(workshopId, criteria.status(), criteria.vehicleId(),
                        criteria.customerId(), platePattern, from, to, Pagination.of(page, size, Sort.unsorted())),
                mapper::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderBoardResponse board(Long workshopId) {
        Map<OrderStatus, List<OrderSummaryResponse>> columns = orderRepository
                .findAllByWorkshopAndStatuses(workshopId, ACTIVE_STATUSES).stream()
                .collect(Collectors.groupingBy(ServiceOrder::getStatus,
                        Collectors.mapping(mapper::toSummary, Collectors.toList())));
        return new OrderBoardResponse(columns.getOrDefault(OrderStatus.OPEN, List.of()),
                columns.getOrDefault(OrderStatus.IN_PROGRESS, List.of()),
                columns.getOrDefault(OrderStatus.READY, List.of()));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse get(Long workshopId, Long orderId) {
        ServiceOrder order = orderRepository.findByIdAndWorkshopId(orderId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        return detail(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEventResponse> timeline(Long workshopId, Long orderId) {
        ServiceOrder order = orderRepository.findByIdAndWorkshopId(orderId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        return eventRepository.findAllByOrderIdOrderByCreatedAtAscIdAsc(order.getId()).stream()
                .map(mapper::toEvent)
                .toList();
    }

    @Override
    @Transactional
    public OrderDetailResponse update(AuthenticatedUser staff, Long orderId, UpdateOrderRequest request) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        order.updateDetails(Texts.trimToNull(request.description()), request.mileage());
        orderTimeline.record(order, null, OrderEventType.UPDATED, "Datos de la orden actualizados",
                actor(staff).getFullName());
        return detail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse addItem(AuthenticatedUser staff, Long orderId, OrderItemRequest request) {
        Long workshopId = staff.workshopId();
        ServiceOrder order = locks.lockOrder(workshopId, orderId);
        order.ensureModifiable();
        ServiceOffering service = activeService(workshopId, request.serviceId());
        StaffMember mechanic = mechanicAssignment.picker(workshopId).resolve(service, request.mechanicId());
        OrderItem item = order.addItem(service, mechanic, clock.instant());
        orderRepository.flush();
        orderTimeline.record(order, item, OrderEventType.ITEM_ADDED,
                "Servicio agregado: " + item.getServiceName() + " (" + mechanic.getFullName() + ")",
                actor(staff).getFullName());
        return detail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse removeItem(AuthenticatedUser staff, Long orderId, Long itemId) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        OrderItem item = order.getItem(itemId);
        String actorName = actor(staff).getFullName();
        boolean becameReady = order.removeItem(item, clock.instant());
        orderTimeline.record(order, item, OrderEventType.ITEM_REMOVED, "Servicio quitado: " + item.getServiceName(),
                actorName);
        if (becameReady) {
            orderTimeline.ready(order, actorName);
        }
        return detail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse assignMechanic(AuthenticatedUser staff, Long orderId, Long itemId, Long mechanicId) {
        Long workshopId = staff.workshopId();
        ServiceOrder order = locks.lockOrder(workshopId, orderId);
        OrderItem item = order.getItem(itemId);
        if (item.isAssignedTo(mechanicId)) {
            return detail(order);
        }
        StaffMember mechanic = mechanicAssignment.validate(workshopId, mechanicId, item.getService());
        order.assignMechanic(item, mechanic);
        orderTimeline.record(order, item, OrderEventType.MECHANIC_ASSIGNED,
                item.getServiceName() + " reasignado a " + mechanic.getFullName(), actor(staff).getFullName());
        return detail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse deliver(AuthenticatedUser staff, Long orderId) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        order.deliver(clock.instant());
        orderTimeline.record(order, null, OrderEventType.DELIVERED, "Vehículo entregado a su propietario",
                actor(staff).getFullName());
        return detail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancel(AuthenticatedUser staff, Long orderId, String reason) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        String cleanReason = reason.trim();
        order.cancel(cleanReason, clock.instant());
        orderTimeline.record(order, null, OrderEventType.CANCELLED, "Orden cancelada: " + cleanReason,
                actor(staff).getFullName());
        return detail(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MechanicOptionResponse> mechanicOptions(Long workshopId, Long serviceId) {
        if (serviceId != null) {
            serviceOfferingService.getEntity(workshopId, serviceId);
        }
        return mechanicAssignment.options(workshopId, serviceId);
    }

    // ---------------------------------------------------------------- auxiliares

    private OrderDetailResponse detail(ServiceOrder order) {
        return mapper.toDetail(order, evidenceRepository.findAllByOrder(order.getId()));
    }

    private StaffMember actor(AuthenticatedUser staff) {
        return staffService.getEntity(staff.workshopId(), staff.staffId());
    }

    private ServiceOffering activeService(Long workshopId, Long serviceId) {
        ServiceOffering service = serviceOfferingService.getEntity(workshopId, serviceId);
        if (!service.isActive()) {
            throw new BusinessRuleException("El servicio \"" + service.getName() + "\" está inactivo.");
        }
        return service;
    }

    private static void ensureDistinctServices(List<OrderItemRequest> items) {
        Set<Long> seen = new HashSet<>();
        for (OrderItemRequest item : items) {
            if (!seen.add(item.serviceId())) {
                throw new InvalidRequestException("Cada servicio puede figurar una sola vez en la orden.");
            }
        }
    }
}
