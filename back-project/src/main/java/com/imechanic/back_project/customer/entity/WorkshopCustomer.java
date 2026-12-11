package com.imechanic.back_project.customer.entity;

import com.imechanic.back_project.workshop.entity.Workshop;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.Instant;

/** Un taller atiende (o atendió) a un cliente: solo así lo ve en su lista. */
@Entity
@Table(name = "workshop_customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkshopCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static WorkshopCustomer of(Workshop workshop, Customer customer) {
        WorkshopCustomer link = new WorkshopCustomer();
        link.workshop = workshop;
        link.customer = customer;
        return link;
    }
}
