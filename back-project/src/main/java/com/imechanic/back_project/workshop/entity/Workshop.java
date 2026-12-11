package com.imechanic.back_project.workshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/** Taller: cada taller es una empresa independiente y solo ve sus propios datos. */
@Entity
@Table(name = "workshop")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    /** RUC u otro identificador fiscal (opcional). */
    @Column(name = "tax_id", length = 20)
    private String taxId;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(nullable = false, length = 20)
    private String phone;

    /** Siguiente correlativo de orden (ORD-0001, ORD-0002...). */
    @Column(name = "next_order_number", nullable = false)
    private int nextOrderNumber;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static Workshop register(String name, String taxId, String address, String phone) {
        Workshop workshop = new Workshop();
        workshop.nextOrderNumber = 1;
        workshop.updateProfile(name, taxId, address, phone);
        return workshop;
    }

    public void updateProfile(String name, String taxId, String address, String phone) {
        this.name = name;
        this.taxId = taxId;
        this.address = address;
        this.phone = phone;
    }

    /** Toma el correlativo y avanza el contador. Llamar con la fila bloqueada (ver WorkshopRepository). */
    public int takeNextOrderNumber() {
        return nextOrderNumber++;
    }
}
