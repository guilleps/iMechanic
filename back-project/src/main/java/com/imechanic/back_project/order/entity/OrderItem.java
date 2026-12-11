package com.imechanic.back_project.order.entity;

import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.workshop.entity.StaffMember;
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
 * Servicio dentro de una orden, asignado a un mecánico. Guarda una copia del nombre, el precio y el checklist
 * del catálogo al momento de agregarse. Sus cambios de estado pasan por {@link ServiceOrder}, que recalcula
 * el estado de la orden.
 */
@Entity
@Table(name = "order_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    /** Tope de avance de un servicio en progreso: el 100 % solo se alcanza al terminarlo. */
    static final int MAX_IN_PROGRESS = 95;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ServiceOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_offering_id", nullable = false)
    private ServiceOffering service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mechanic_id", nullable = false)
    private StaffMember mechanic;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceCategory category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<OrderItemStep> steps = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static OrderItem of(ServiceOrder order, ServiceOffering service, StaffMember mechanic) {
        OrderItem item = new OrderItem();
        item.order = order;
        item.service = service;
        item.mechanic = mechanic;
        item.serviceName = service.getName();
        item.category = service.getCategory();
        item.price = service.getBasePrice();
        item.status = ItemStatus.PENDING;
        List<String> stepNames = service.getSteps();
        for (int i = 0; i < stepNames.size(); i++) {
            item.steps.add(OrderItemStep.of(item, i, stepNames.get(i)));
        }
        return item;
    }

    public List<OrderItemStep> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    public boolean isAssignedTo(Long staffId) {
        return mechanic.getId().equals(staffId);
    }

    public long completedSteps() {
        return steps.stream().filter(OrderItemStep::isCompleted).count();
    }

    /** Avance de 0 a 100: según el checklist si lo tiene; sin checklist, 50 mientras está en progreso. */
    public int progress() {
        return switch (status) {
            case PENDING -> 0;
            case COMPLETED -> 100;
            case IN_PROGRESS -> steps.isEmpty() ? 50
                    : (int) Math.min(MAX_IN_PROGRESS, Math.round(completedSteps() * 100.0 / steps.size()));
        };
    }

    void assign(StaffMember mechanic) {
        if (status == ItemStatus.COMPLETED) {
            throw new BusinessRuleException("El servicio \"" + serviceName + "\" ya se terminó.");
        }
        this.mechanic = mechanic;
    }

    void start(Instant now) {
        if (status != ItemStatus.PENDING) {
            throw new BusinessRuleException("El servicio \"" + serviceName + "\" ya se inició.");
        }
        status = ItemStatus.IN_PROGRESS;
        startedAt = now;
    }

    void setStepCompleted(Long stepId, boolean completed, Instant now) {
        if (status != ItemStatus.IN_PROGRESS) {
            throw new BusinessRuleException(status == ItemStatus.PENDING
                    ? "Inicia el servicio antes de marcar su checklist."
                    : "El servicio ya se terminó; su checklist no se puede cambiar.");
        }
        steps.stream()
                .filter(step -> step.getId().equals(stepId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Paso no encontrado"))
                .mark(completed, now);
    }

    void complete(Instant now) {
        if (status != ItemStatus.IN_PROGRESS) {
            throw new BusinessRuleException(status == ItemStatus.PENDING
                    ? "Inicia el servicio antes de terminarlo."
                    : "El servicio ya se terminó.");
        }
        long pending = steps.size() - completedSteps();
        if (pending > 0) {
            throw new BusinessRuleException("Faltan " + pending + " paso(s) del checklist para terminar el servicio.");
        }
        status = ItemStatus.COMPLETED;
        completedAt = now;
    }
}
