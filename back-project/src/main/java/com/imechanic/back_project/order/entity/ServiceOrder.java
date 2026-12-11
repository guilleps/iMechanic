package com.imechanic.back_project.order.entity;

import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Orden de servicio: un vehículo que ingresa al taller con uno o más servicios. Es el agregado que concentra
 * las reglas de estado; quien la modifica debe tenerla bloqueada (ver ServiceOrderRepository#findForUpdate)
 * para que dos mecánicos que terminan a la vez no pierdan el paso a READY.
 */
@Entity
@Table(name = "service_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceOrder {

    public static final int MAX_ITEMS = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    /** Correlativo dentro del taller. */
    @Column(nullable = false)
    private int number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    /** Propietario del vehículo al abrir la orden: si luego lo vende, la orden sigue siendo suya. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private StaffMember createdBy;

    /** Motivo de la visita o problema que reporta el cliente. */
    @Column(length = 1000)
    private String description;

    @Column
    private Integer mileage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "ready_at")
    private Instant readyAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static ServiceOrder open(Workshop workshop, int number, Vehicle vehicle, Customer customer,
                                    StaffMember createdBy, String description, Integer mileage) {
        ServiceOrder order = new ServiceOrder();
        order.workshop = workshop;
        order.number = number;
        order.vehicle = vehicle;
        order.customer = customer;
        order.createdBy = createdBy;
        order.description = description;
        order.mileage = mileage;
        order.status = OrderStatus.OPEN;
        order.totalAmount = BigDecimal.ZERO;
        return order;
    }

    public static String code(int number) {
        return "ORD-%04d".formatted(number);
    }

    public String getCode() {
        return code(number);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderItem getItem(Long itemId) {
        return items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado en la orden"));
    }

    /** Promedio del avance de sus servicios (0 a 100). */
    public int progress() {
        if (status == OrderStatus.DELIVERED) {
            return 100;
        }
        return items.isEmpty() ? 0
                : (int) Math.round(items.stream().mapToInt(OrderItem::progress).average().orElse(0));
    }

    // ---------------------------------------------------------------- recepción (personal de atención)

    public void updateDetails(String description, Integer mileage) {
        ensureModifiable();
        this.description = description;
        this.mileage = mileage;
    }

    /** Agrega un servicio. En una orden lista, la devuelve a "en progreso". */
    public OrderItem addItem(ServiceOffering service, StaffMember mechanic, Instant now) {
        ensureModifiable();
        if (items.size() >= MAX_ITEMS) {
            throw new BusinessRuleException("Una orden admite hasta " + MAX_ITEMS + " servicios.");
        }
        if (items.stream().anyMatch(item -> item.getService().getId().equals(service.getId()))) {
            throw new BusinessRuleException("La orden ya incluye \"" + service.getName() + "\".");
        }
        OrderItem item = OrderItem.of(this, service, mechanic);
        items.add(item);
        recalculateTotal();
        refreshStatus(now);
        return item;
    }

    /**
     * Quita un servicio que aún no empezó.
     *
     * @return true si con ello todos los demás quedan terminados y la orden pasa a READY
     */
    public boolean removeItem(OrderItem item, Instant now) {
        ensureModifiable();
        if (item.getStatus() != ItemStatus.PENDING) {
            throw new BusinessRuleException("Solo se puede quitar un servicio que aún no empezó.");
        }
        if (items.size() == 1) {
            throw new BusinessRuleException("La orden debe tener al menos un servicio. Si ya no se atenderá, "
                    + "cancélala.");
        }
        items.remove(item);
        recalculateTotal();
        return refreshStatus(now);
    }

    public void assignMechanic(OrderItem item, StaffMember mechanic) {
        ensureModifiable();
        item.assign(mechanic);
    }

    public void deliver(Instant now) {
        if (status != OrderStatus.READY) {
            throw new BusinessRuleException("Solo se entrega una orden lista (con todos sus servicios terminados).");
        }
        status = OrderStatus.DELIVERED;
        deliveredAt = now;
    }

    public void cancel(String reason, Instant now) {
        if (status != OrderStatus.OPEN) {
            throw new BusinessRuleException("Solo se cancela una orden en la que ningún servicio ha empezado.");
        }
        status = OrderStatus.CANCELLED;
        cancelledAt = now;
        cancelReason = reason;
    }

    // ---------------------------------------------------------------- trabajo del mecánico

    public void startItem(OrderItem item, Instant now) {
        ensureModifiable();
        item.start(now);
        refreshStatus(now);
    }

    public void setStepCompleted(OrderItem item, Long stepId, boolean completed, Instant now) {
        ensureModifiable();
        item.setStepCompleted(stepId, completed, now);
    }

    /** @return true si era el último servicio pendiente y la orden pasa a READY */
    public boolean completeItem(OrderItem item, Instant now) {
        ensureModifiable();
        item.complete(now);
        return refreshStatus(now);
    }

    // ---------------------------------------------------------------- reglas internas

    /** Una orden entregada o cancelada ya no cambia. */
    public void ensureModifiable() {
        if (status == OrderStatus.DELIVERED) {
            throw new BusinessRuleException("La orden ya fue entregada y no se puede modificar.");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("La orden fue cancelada y no se puede modificar.");
        }
    }

    /**
     * Deriva el estado de los servicios: todos pendientes → OPEN; todos terminados → READY; si no, IN_PROGRESS.
     *
     * @return true si la orden acaba de pasar a READY
     */
    private boolean refreshStatus(Instant now) {
        boolean allPending = items.stream().allMatch(item -> item.getStatus() == ItemStatus.PENDING);
        boolean allCompleted = items.stream().allMatch(item -> item.getStatus() == ItemStatus.COMPLETED);
        OrderStatus next = allPending ? OrderStatus.OPEN
                : allCompleted ? OrderStatus.READY
                : OrderStatus.IN_PROGRESS;
        boolean becameReady = next == OrderStatus.READY && status != OrderStatus.READY;
        if (becameReady) {
            readyAt = now;
        } else if (next != OrderStatus.READY) {
            readyAt = null;
        }
        status = next;
        return becameReady;
    }

    private void recalculateTotal() {
        totalAmount = items.stream().map(OrderItem::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
