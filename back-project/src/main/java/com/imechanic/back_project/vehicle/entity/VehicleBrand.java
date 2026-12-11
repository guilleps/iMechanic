package com.imechanic.back_project.vehicle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/** Marca del catálogo (cargado por migración). */
@Entity
@Immutable
@Table(name = "vehicle_brand")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehicleBrand {

    @Id
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;
}
