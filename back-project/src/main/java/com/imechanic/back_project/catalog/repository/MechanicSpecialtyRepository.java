package com.imechanic.back_project.catalog.repository;

import com.imechanic.back_project.catalog.entity.MechanicSpecialty;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.workshop.entity.StaffMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MechanicSpecialtyRepository extends JpaRepository<MechanicSpecialty, Long> {

    @Query("""
            select ms from MechanicSpecialty ms join fetch ms.service s
            where ms.mechanic.id = :mechanicId
            order by s.name""")
    List<MechanicSpecialty> findAllByMechanic(@Param("mechanicId") Long mechanicId);

    boolean existsByMechanicIdAndServiceId(Long mechanicId, Long serviceId);

    /** Mecánicos del taller con cuenta en el estado indicado que saben realizar el servicio. */
    @Query("""
            select m from MechanicSpecialty ms join ms.mechanic m join fetch m.user u
            where ms.service.id = :serviceId and m.workshop.id = :workshopId
              and u.role = :role and u.status = :status
            order by m.firstName, m.lastName""")
    List<StaffMember> findMechanicsFor(@Param("workshopId") Long workshopId, @Param("serviceId") Long serviceId,
                                       @Param("role") Role role, @Param("status") AccountStatus status);
}
