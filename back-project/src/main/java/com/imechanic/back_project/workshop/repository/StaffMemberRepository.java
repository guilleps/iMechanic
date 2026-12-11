package com.imechanic.back_project.workshop.repository;

import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.workshop.entity.StaffMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StaffMemberRepository extends JpaRepository<StaffMember, Long> {

    @EntityGraph(attributePaths = {"workshop", "user"})
    Optional<StaffMember> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"workshop", "user"})
    Optional<StaffMember> findByIdAndWorkshopId(Long id, Long workshopId);

    @Query("""
            select s from StaffMember s join fetch s.user u
            where s.workshop.id = :workshopId and (:role is null or u.role = :role)
            order by s.firstName, s.lastName""")
    List<StaffMember> findAllByWorkshop(@Param("workshopId") Long workshopId, @Param("role") Role role);
}
