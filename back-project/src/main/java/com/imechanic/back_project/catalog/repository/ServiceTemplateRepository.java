package com.imechanic.back_project.catalog.repository;

import com.imechanic.back_project.catalog.entity.ServiceTemplate;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceTemplateRepository extends JpaRepository<ServiceTemplate, Long> {

    @EntityGraph(attributePaths = "steps")
    List<ServiceTemplate> findAllByOrderByCategoryAscNameAsc();

    @EntityGraph(attributePaths = "steps")
    Optional<ServiceTemplate> findWithStepsById(Long id);
}
