package com.imechanic.back_project.order.entity;

import com.imechanic.back_project.workshop.entity.StaffMember;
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

/**
 * Foto de evidencia. Sin ítem: tomada en recepción (estado del vehículo al ingresar o al entregar).
 * Con ítem: tomada por el mecánico durante ese servicio. El cliente las ve en su orden.
 */
@Entity
@Table(name = "evidence")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Evidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ServiceOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItem item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_id", nullable = false)
    private StaffMember uploadedBy;

    @Column(length = 500)
    private String description;

    @Column(name = "storage_key", nullable = false, length = 255)
    private String storageKey;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static Evidence of(ServiceOrder order, OrderItem item, StaffMember uploadedBy, String description,
                              String storageKey, String url, String contentType, long sizeBytes) {
        Evidence evidence = new Evidence();
        evidence.order = order;
        evidence.item = item;
        evidence.uploadedBy = uploadedBy;
        evidence.description = description;
        evidence.storageKey = storageKey;
        evidence.url = url;
        evidence.contentType = contentType;
        evidence.sizeBytes = sizeBytes;
        return evidence;
    }

    public Long getItemId() {
        return item == null ? null : item.getId();
    }
}
