package com.imechanic.back_project.catalog.repository;

import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    Optional<ServiceOffering> findByIdAndWorkshopId(Long id, Long workshopId);

    List<ServiceOffering> findAllByIdInAndWorkshopId(Collection<Long> ids, Long workshopId);

    boolean existsByWorkshopIdAndName(Long workshopId, String name);

    boolean existsByWorkshopIdAndNameAndIdNot(Long workshopId, String name, Long id);

    @Query("select lower(s.name) from ServiceOffering s where s.workshop.id = :workshopId")
    Set<String> findLowerCaseNames(@Param("workshopId") Long workshopId);

    /** Catálogo del taller; los pasos se cargan por lotes (default_batch_fetch_size). */
    @Query("""
            select s from ServiceOffering s
            where s.workshop.id = :workshopId
              and (:active is null or s.active = :active)
              and (:category is null or s.category = :category)
              and (:pattern is null or lower(s.name) like :pattern)
            order by s.category, s.name""")
    List<ServiceOffering> search(@Param("workshopId") Long workshopId, @Param("active") Boolean active,
                                 @Param("category") ServiceCategory category, @Param("pattern") String pattern);
}
