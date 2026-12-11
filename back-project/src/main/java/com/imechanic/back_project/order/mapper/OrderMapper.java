package com.imechanic.back_project.order.mapper;

import com.imechanic.back_project.customer.mapper.CustomerMapper;
import com.imechanic.back_project.order.controller.response.EvidenceResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskSummaryResponse;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderItemResponse;
import com.imechanic.back_project.order.controller.response.OrderStepResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.controller.response.OrderVehicleInfo;
import com.imechanic.back_project.order.controller.response.OrderWorkshopInfo;
import com.imechanic.back_project.order.controller.response.PersonRef;
import com.imechanic.back_project.order.entity.Evidence;
import com.imechanic.back_project.order.entity.OrderEvent;
import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.entity.OrderItemStep;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final CustomerMapper customerMapper;

    public OrderDetailResponse toDetail(ServiceOrder order, List<Evidence> evidences) {
        Workshop workshop = order.getWorkshop();
        return new OrderDetailResponse(order.getId(), order.getCode(), order.getStatus(), order.progress(),
                order.getDescription(), order.getMileage(), order.getTotalAmount(),
                new OrderWorkshopInfo(workshop.getId(), workshop.getName(), workshop.getTaxId(),
                        workshop.getAddress(), workshop.getPhone()),
                toVehicle(order.getVehicle()), customerMapper.toSummary(order.getCustomer()),
                toPerson(order.getCreatedBy()),
                order.getItems().stream().map(this::toItem).toList(),
                evidences.stream().map(this::toEvidence).toList(),
                order.getCreatedAt(), order.getReadyAt(), order.getDeliveredAt(), order.getCancelledAt(),
                order.getCancelReason());
    }

    public OrderSummaryResponse toSummary(ServiceOrder order) {
        Vehicle vehicle = order.getVehicle();
        return new OrderSummaryResponse(order.getId(), order.getCode(), order.getStatus(), order.progress(),
                order.getWorkshop().getName(), vehicle.getPlate(), vehicle.getDisplayName(),
                order.getCustomer().getFullName(), order.getItems().size(), order.getTotalAmount(),
                order.getCreatedAt(), order.getReadyAt(), order.getDeliveredAt());
    }

    public OrderItemResponse toItem(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getService().getId(), item.getServiceName(),
                item.getCategory(), item.getPrice(), item.getStatus(), item.progress(), toPerson(item.getMechanic()),
                toSteps(item), item.getStartedAt(), item.getCompletedAt());
    }

    public EvidenceResponse toEvidence(Evidence evidence) {
        return new EvidenceResponse(evidence.getId(), evidence.getItemId(), evidence.getUrl(),
                evidence.getContentType(), evidence.getDescription(), toPerson(evidence.getUploadedBy()),
                evidence.getCreatedAt());
    }

    public OrderEventResponse toEvent(OrderEvent event) {
        return new OrderEventResponse(event.getId(), event.getType(), event.getMessage(), event.getActorName(),
                event.getItemId(), event.getCreatedAt());
    }

    public MechanicTaskSummaryResponse toTaskSummary(OrderItem item) {
        ServiceOrder order = item.getOrder();
        Vehicle vehicle = order.getVehicle();
        return new MechanicTaskSummaryResponse(item.getId(), order.getId(), order.getCode(), vehicle.getPlate(),
                vehicle.getDisplayName(), item.getServiceName(), item.getCategory(), item.getStatus(),
                item.progress(), item.getSteps().size(), item.completedSteps(), item.getCreatedAt(),
                item.getStartedAt(), item.getCompletedAt());
    }

    /** Incluye las fotos de recepción (sin ítem) y las de esta tarea; no las de otros mecánicos. */
    public MechanicTaskResponse toTask(OrderItem item, List<Evidence> orderEvidences) {
        ServiceOrder order = item.getOrder();
        List<EvidenceResponse> evidences = orderEvidences.stream()
                .filter(e -> e.getItemId() == null || Objects.equals(e.getItemId(), item.getId()))
                .map(this::toEvidence)
                .toList();
        return new MechanicTaskResponse(item.getId(), order.getId(), order.getCode(), order.getStatus(),
                order.getDescription(), order.getMileage(), toVehicle(order.getVehicle()), item.getServiceName(),
                item.getCategory(), item.getStatus(), item.progress(), toSteps(item), evidences,
                item.getCreatedAt(), item.getStartedAt(), item.getCompletedAt());
    }

    public PersonRef toPerson(StaffMember member) {
        return new PersonRef(member.getId(), member.getFullName());
    }

    private OrderVehicleInfo toVehicle(Vehicle vehicle) {
        return new OrderVehicleInfo(vehicle.getId(), vehicle.getPlate(), vehicle.getBrand(), vehicle.getModel(),
                vehicle.getYear(), vehicle.getColor(), vehicle.getType());
    }

    private List<OrderStepResponse> toSteps(OrderItem item) {
        return item.getSteps().stream().map(this::toStep).toList();
    }

    private OrderStepResponse toStep(OrderItemStep step) {
        return new OrderStepResponse(step.getId(), step.getPosition(), step.getName(), step.isCompleted(),
                step.getCompletedAt());
    }
}
