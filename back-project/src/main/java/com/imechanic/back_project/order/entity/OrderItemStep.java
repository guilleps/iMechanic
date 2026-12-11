package com.imechanic.back_project.order.entity;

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

import java.time.Instant;

/** Paso del checklist de un servicio de la orden (copiado del catálogo al crear el ítem). */
@Entity
@Table(name = "order_item_step")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItemStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem item;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "completed_at")
    private Instant completedAt;

    static OrderItemStep of(OrderItem item, int position, String name) {
        OrderItemStep step = new OrderItemStep();
        step.item = item;
        step.position = position;
        step.name = name;
        return step;
    }

    void mark(boolean completed, Instant now) {
        this.completed = completed;
        this.completedAt = completed ? now : null;
    }
}
