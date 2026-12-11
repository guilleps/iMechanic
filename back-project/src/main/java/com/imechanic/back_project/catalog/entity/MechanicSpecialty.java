package com.imechanic.back_project.catalog.entity;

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

/** Servicio que un mecánico sabe realizar: solo se le asignan tareas de sus especialidades. */
@Entity
@Table(name = "mechanic_specialty")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MechanicSpecialty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_member_id", nullable = false)
    private StaffMember mechanic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_offering_id", nullable = false)
    private ServiceOffering service;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static MechanicSpecialty of(StaffMember mechanic, ServiceOffering service) {
        MechanicSpecialty specialty = new MechanicSpecialty();
        specialty.mechanic = mechanic;
        specialty.service = service;
        return specialty;
    }
}
