package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.config.AppProperties;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.order.entity.OrderEvent;
import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.OrderEventType;
import com.imechanic.back_project.order.event.OrderReadyEvent;
import com.imechanic.back_project.order.repository.OrderEventRepository;
import com.imechanic.back_project.workshop.entity.Workshop;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Registra el historial de las órdenes y dispara los avisos al cliente. */
@Component
@RequiredArgsConstructor
public class OrderTimeline {

    static final String CUSTOMER_ORDER_PATH = "/customer/orders/";

    private final OrderEventRepository repository;
    private final ApplicationEventPublisher eventPublisher;
    private final AppProperties appProperties;

    public void record(ServiceOrder order, OrderItem item, OrderEventType type, String message, String actorName) {
        repository.save(OrderEvent.of(order, item == null ? null : item.getId(), type, message, actorName));
    }

    /** La orden acaba de quedar lista: lo registra y, si el cliente tiene correo, se lo avisa (tras el commit). */
    public void ready(ServiceOrder order, String actorName) {
        record(order, null, OrderEventType.READY, "Todos los servicios terminados: vehículo listo para recoger",
                actorName);
        Customer customer = order.getCustomer();
        if (customer.getEmail() == null) {
            return;
        }
        Workshop workshop = order.getWorkshop();
        String portalLink = customer.isSelfManaged()
                ? appProperties.frontendLink(CUSTOMER_ORDER_PATH + order.getId())
                : null;
        eventPublisher.publishEvent(new OrderReadyEvent(customer.getEmail(), customer.getFirstName(),
                order.getCode(), order.getVehicle().getPlate(), order.getVehicle().getDisplayName(),
                workshop.getName(), workshop.getAddress(), workshop.getPhone(), portalLink));
    }
}
