package com.imechanic.back_project.workshop.repository;

import com.imechanic.back_project.workshop.entity.Workshop;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    /** Bloquea la fila: dos órdenes creadas a la vez no reciben el mismo correlativo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Workshop w where w.id = :id")
    Optional<Workshop> findByIdForUpdate(@Param("id") Long id);
}
