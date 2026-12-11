package com.imechanic.back_project.order.repository;

import com.imechanic.back_project.order.entity.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EvidenceRepository extends JpaRepository<Evidence, Long> {

    @Query("""
            select e from Evidence e join fetch e.uploadedBy left join fetch e.item
            where e.order.id = :orderId order by e.createdAt, e.id""")
    List<Evidence> findAllByOrder(@Param("orderId") Long orderId);

    Optional<Evidence> findByIdAndOrderId(Long id, Long orderId);

    long countByOrderId(Long orderId);

    boolean existsByUploadedById(Long staffId);
}
