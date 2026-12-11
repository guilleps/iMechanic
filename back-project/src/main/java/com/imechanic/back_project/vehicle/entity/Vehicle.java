package com.imechanic.back_project.vehicle.entity;

import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.vehicle.enumeration.VehicleType;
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
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Vehículo, identificado por su placa (única en la plataforma). Marca y modelo se guardan siempre como texto;
 * si vienen del catálogo, además se enlaza el modelo.
 */
@Entity
@Table(name = "vehicle")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Customer owner;

    /** Normalizada: mayúsculas, sin espacios ni guiones. */
    @Column(nullable = false, unique = true, length = 10)
    private String plate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id")
    private VehicleModel catalogModel;

    @Column(nullable = false, length = 60)
    private String brand;

    @Column(nullable = false, length = 60)
    private String model;

    @Column(name = "year")
    private Integer year;

    @Column(length = 30)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VehicleType type;

    /** false: el propietario lo retiró de su garaje (su historial de órdenes se conserva). */
    @Column(nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static Vehicle register(Customer owner, String plate, VehicleDescription description) {
        Vehicle vehicle = new Vehicle();
        vehicle.owner = owner;
        vehicle.plate = plate;
        vehicle.active = true;
        vehicle.describe(description);
        return vehicle;
    }

    public void update(String plate, VehicleDescription description) {
        this.plate = plate;
        describe(description);
    }

    /** Pasa a otro propietario (vehículo vendido) y vuelve a estar activo. */
    public void transferTo(Customer newOwner) {
        this.owner = newOwner;
        this.active = true;
    }

    public void archive() {
        this.active = false;
    }

    public boolean isOwnedBy(Long customerId) {
        return owner.getId().equals(customerId);
    }

    public String getDisplayName() {
        return brand + " " + model;
    }

    private void describe(VehicleDescription description) {
        this.catalogModel = description.catalogModel();
        this.brand = description.brand();
        this.model = description.model();
        this.year = description.year();
        this.color = description.color();
        this.type = description.type();
    }
}
