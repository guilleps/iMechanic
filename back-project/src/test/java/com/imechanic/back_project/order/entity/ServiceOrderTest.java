package com.imechanic.back_project.order.entity;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.vehicle.entity.VehicleDescription;
import com.imechanic.back_project.vehicle.enumeration.VehicleType;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas de estado de la orden y sus servicios, sin base de datos. */
class ServiceOrderTest {

    private static final Instant NOW = Instant.parse("2026-01-15T15:00:00Z");

    private final AtomicLong ids = new AtomicLong();
    private Workshop workshop;
    private StaffMember mechanic;
    private ServiceOffering withSteps;
    private ServiceOffering withoutSteps;
    private ServiceOrder order;

    @BeforeEach
    void setUp() {
        workshop = Workshop.register("Taller", null, "Av. 1", "999999999");
        mechanic = withId(StaffMember.create(workshop, UserAccount.invite("m@test.pe", Role.MECHANIC), "Mario",
                "Paz", null));
        withSteps = withId(ServiceOffering.create(workshop, "Cambio de aceite", null, ServiceCategory.MAINTENANCE,
                new BigDecimal("120.00"), List.of("Drenar", "Cambiar filtro", "Llenar", "Revisar fugas")));
        withoutSteps = withId(ServiceOffering.create(workshop, "Lavado", null, ServiceCategory.OTHER,
                new BigDecimal("30.50"), List.of()));
        Customer customer = Customer.create(null, "Ana", "Ríos", null, null);
        Vehicle vehicle = Vehicle.register(customer, "ABC123",
                new VehicleDescription(null, "Toyota", "Yaris", 2018, null, VehicleType.CAR));
        order = ServiceOrder.open(workshop, 7, vehicle, customer, mechanic, "Ruido", 1000);
    }

    @Test
    void newOrderIsOpenWithCodeAndTotal() {
        add(withSteps);
        add(withoutSteps);
        assertThat(order.getCode()).isEqualTo("ORD-0007");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.OPEN);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("150.50");
        assertThat(order.progress()).isZero();
    }

    @Test
    void statusFollowsItems() {
        OrderItem oil = add(withSteps);
        OrderItem wash = add(withoutSteps);

        order.startItem(wash, NOW);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(order.completeItem(wash, NOW)).isFalse();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);

        order.startItem(oil, NOW);
        oil.getSteps().forEach(step -> order.setStepCompleted(oil, step.getId(), true, NOW));
        assertThat(order.completeItem(oil, NOW)).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY);
        assertThat(order.getReadyAt()).isEqualTo(NOW);
        assertThat(order.progress()).isEqualTo(100);

        order.deliver(NOW);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThatThrownBy(() -> order.addItem(withSteps, mechanic, NOW)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void itemStatesAlwaysGoPendingInProgressCompleted() {
        OrderItem oil = add(withSteps);
        Long stepId = oil.getSteps().getFirst().getId();

        assertThatThrownBy(() -> order.completeItem(oil, NOW)).hasMessageContaining("Inicia el servicio");
        assertThatThrownBy(() -> order.setStepCompleted(oil, stepId, true, NOW))
                .hasMessageContaining("Inicia el servicio");

        order.startItem(oil, NOW);
        assertThatThrownBy(() -> order.startItem(oil, NOW)).hasMessageContaining("ya se inició");
        assertThatThrownBy(() -> order.completeItem(oil, NOW)).hasMessageContaining("Faltan 4 paso(s)");

        oil.getSteps().forEach(step -> order.setStepCompleted(oil, step.getId(), true, NOW));
        order.completeItem(oil, NOW);
        assertThat(oil.getStatus()).isEqualTo(ItemStatus.COMPLETED);
        assertThatThrownBy(() -> order.setStepCompleted(oil, stepId, false, NOW)).hasMessageContaining("ya se terminó");
    }

    @Test
    void progressUsesChecklistAndCapsUntilCompleted() {
        OrderItem oil = add(withSteps);
        OrderItem wash = add(withoutSteps);
        order.startItem(oil, NOW);
        order.startItem(wash, NOW);
        List<OrderItemStep> steps = oil.getSteps();

        order.setStepCompleted(oil, steps.get(0).getId(), true, NOW);
        order.setStepCompleted(oil, steps.get(1).getId(), true, NOW);
        assertThat(oil.progress()).isEqualTo(50);
        assertThat(wash.progress()).isEqualTo(50);

        steps.forEach(step -> order.setStepCompleted(oil, step.getId(), true, NOW));
        assertThat(oil.progress()).isEqualTo(95);
        order.setStepCompleted(oil, steps.get(3).getId(), false, NOW);
        assertThat(steps.get(3).getCompletedAt()).isNull();
        assertThat(oil.progress()).isEqualTo(75);
        assertThat(order.progress()).isEqualTo(63);
    }

    @Test
    void addingToReadyOrderReturnsItToInProgress() {
        OrderItem wash = add(withoutSteps);
        order.startItem(wash, NOW);
        order.completeItem(wash, NOW);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY);

        add(withSteps);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(order.getReadyAt()).isNull();
    }

    @Test
    void onlyPendingItemsCanBeRemovedAndNeverTheLastOne() {
        OrderItem oil = add(withSteps);
        assertThatThrownBy(() -> order.removeItem(oil, NOW)).hasMessageContaining("al menos un servicio");

        OrderItem wash = add(withoutSteps);
        order.startItem(wash, NOW);
        assertThatThrownBy(() -> order.removeItem(wash, NOW)).hasMessageContaining("aún no empezó");

        order.completeItem(wash, NOW);
        assertThat(order.removeItem(oil, NOW)).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("30.50");
    }

    @Test
    void sameServiceOnlyOnce() {
        add(withSteps);
        assertThatThrownBy(() -> add(withSteps)).hasMessageContaining("ya incluye");
    }

    @Test
    void cancelOnlyBeforeWorkStartsAndDeliverOnlyWhenReady() {
        OrderItem wash = add(withoutSteps);
        assertThatThrownBy(() -> order.deliver(NOW)).hasMessageContaining("lista");
        order.startItem(wash, NOW);
        assertThatThrownBy(() -> order.cancel("x", NOW)).hasMessageContaining("ningún servicio");

        ServiceOrder other = ServiceOrder.open(workshop, 8, order.getVehicle(), order.getCustomer(), mechanic, null,
                null);
        other.addItem(withSteps, mechanic, NOW);
        other.cancel("Desistió", NOW);
        assertThat(other.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThatThrownBy(() -> other.updateDetails("x", 1)).hasMessageContaining("cancelada");
    }

    @Test
    void itemsKeepCatalogSnapshot() {
        OrderItem oil = add(withSteps);
        withSteps.update("Otro nombre", null, ServiceCategory.REPAIR, new BigDecimal("999"), List.of("Uno"));
        assertThat(oil.getServiceName()).isEqualTo("Cambio de aceite");
        assertThat(oil.getPrice()).isEqualByComparingTo("120.00");
        assertThat(oil.getSteps()).extracting(OrderItemStep::getName)
                .containsExactly("Drenar", "Cambiar filtro", "Llenar", "Revisar fugas");
    }

    private OrderItem add(ServiceOffering service) {
        OrderItem item = withId(order.addItem(service, mechanic, NOW));
        item.getSteps().forEach(this::withId);
        return item;
    }

    private <T> T withId(T entity) {
        ReflectionTestUtils.setField(entity, "id", ids.incrementAndGet());
        return entity;
    }
}
