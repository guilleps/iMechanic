package com.imechanic.back_project.vehicle.repository;

import com.imechanic.back_project.vehicle.entity.VehicleBrand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleBrandRepository extends JpaRepository<VehicleBrand, Long> {

    List<VehicleBrand> findAllByOrderByNameAsc();
}
