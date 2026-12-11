package com.imechanic.back_project.vehicle.repository;

import com.imechanic.back_project.vehicle.entity.VehicleModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleModelRepository extends JpaRepository<VehicleModel, Long> {

    List<VehicleModel> findAllByBrandIdOrderByNameAsc(Long brandId);

    @EntityGraph(attributePaths = "brand")
    Optional<VehicleModel> findWithBrandById(Long id);
}
