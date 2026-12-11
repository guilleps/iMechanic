package com.imechanic.back_project.catalog.entity;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.List;

/** Servicio sugerido con su checklist (cargado por migración). Los talleres lo copian a su catálogo. */
@Entity
@Immutable
@Table(name = "service_template")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceTemplate {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceCategory category;

    @ElementCollection
    @CollectionTable(name = "service_template_step", joinColumns = @JoinColumn(name = "template_id"))
    @OrderColumn(name = "position")
    @Column(name = "name", nullable = false, length = 150)
    private List<String> steps = new ArrayList<>();

    public List<String> getSteps() {
        return List.copyOf(steps);
    }
}
