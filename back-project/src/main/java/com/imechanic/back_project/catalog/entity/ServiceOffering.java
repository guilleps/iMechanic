package com.imechanic.back_project.catalog.entity;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.workshop.entity.Workshop;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio que ofrece un taller, con su precio base y su checklist opcional. Las órdenes copian el nombre,
 * el precio y los pasos al crearse: cambiar el servicio después no altera órdenes ya registradas.
 */
@Entity
@Table(name = "service_offering")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceOffering {

    public static final int MAX_STEPS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceCategory category;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    /** Inactivo: no se puede agregar a órdenes nuevas, pero sigue en el historial. */
    @Column(nullable = false)
    private boolean active;

    @ElementCollection
    @CollectionTable(name = "service_offering_step", joinColumns = @JoinColumn(name = "service_offering_id"))
    @OrderColumn(name = "position")
    @Column(name = "name", nullable = false, length = 150)
    private List<String> steps = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static ServiceOffering create(Workshop workshop, String name, String description,
                                         ServiceCategory category, BigDecimal basePrice, List<String> steps) {
        ServiceOffering offering = new ServiceOffering();
        offering.workshop = workshop;
        offering.active = true;
        offering.update(name, description, category, basePrice, steps);
        return offering;
    }

    public void update(String name, String description, ServiceCategory category, BigDecimal basePrice,
                       List<String> steps) {
        if (steps.size() > MAX_STEPS) {
            throw new IllegalArgumentException("Too many steps: " + steps.size());
        }
        this.name = name;
        this.description = description;
        this.category = category;
        this.basePrice = basePrice;
        this.steps.clear();
        this.steps.addAll(steps);
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getSteps() {
        return List.copyOf(steps);
    }

    public boolean belongsTo(Long workshopId) {
        return workshop.getId().equals(workshopId);
    }
}
