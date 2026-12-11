package com.imechanic.back_project.order.entity;

import com.imechanic.back_project.order.enumeration.OrderEventType;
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

import java.time.Instant;

/** Entrada del historial de una orden (lo ven el taller y el cliente). */
@Entity
@Table(name = "order_event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderEvent {

    private static final int MAX_MESSAGE = 255;
    private static final int MAX_ACTOR = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ServiceOrder order;

    /** Ítem relacionado, sin FK: el evento se conserva aunque el ítem se quite. */
    @Column(name = "item_id")
    private Long itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderEventType type;

    @Column(nullable = false, length = MAX_MESSAGE)
    private String message;

    @Column(name = "actor_name", nullable = false, length = MAX_ACTOR)
    private String actorName;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static OrderEvent of(ServiceOrder order, Long itemId, OrderEventType type, String message,
                                String actorName) {
        OrderEvent event = new OrderEvent();
        event.order = order;
        event.itemId = itemId;
        event.type = type;
        event.message = truncate(message, MAX_MESSAGE);
        event.actorName = truncate(actorName, MAX_ACTOR);
        return event;
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }
}
