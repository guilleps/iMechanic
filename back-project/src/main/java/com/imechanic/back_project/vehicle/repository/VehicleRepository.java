package com.imechanic.back_project.vehicle.repository;

import com.imechanic.back_project.vehicle.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    @EntityGraph(attributePaths = {"owner", "owner.user"})
    Optional<Vehicle> findByPlate(String plate);

    @EntityGraph(attributePaths = {"owner", "owner.user"})
    Optional<Vehicle> findWithOwnerById(Long id);

    @EntityGraph(attributePaths = {"owner", "owner.user"})
    Optional<Vehicle> findByIdAndOwnerId(Long id, Long ownerId);

    List<Vehicle> findAllByOwnerIdAndActiveTrueOrderByCreatedAtDesc(Long ownerId);

    boolean existsByPlateAndIdNot(String plate, Long id);

    /** Vehículos de los clientes del taller. El orden va en la consulta: usar Pageable sin Sort. */
    @Query(value = """
            select v from Vehicle v join fetch v.owner o left join fetch o.user
            where exists (select 1 from WorkshopCustomer wc where wc.workshop.id = :workshopId and wc.customer = o)
              and (:customerId is null or o.id = :customerId)
              and (:includeArchived = true or v.active = true)
              and (:pattern is null
                   or lower(v.plate) like :pattern
                   or lower(concat(v.brand, ' ', v.model)) like :pattern
                   or lower(concat(o.firstName, ' ', o.lastName)) like :pattern)
            order by v.plate""",
            countQuery = """
            select count(v) from Vehicle v join v.owner o
            where exists (select 1 from WorkshopCustomer wc where wc.workshop.id = :workshopId and wc.customer = o)
              and (:customerId is null or o.id = :customerId)
              and (:includeArchived = true or v.active = true)
              and (:pattern is null
                   or lower(v.plate) like :pattern
                   or lower(concat(v.brand, ' ', v.model)) like :pattern
                   or lower(concat(o.firstName, ' ', o.lastName)) like :pattern)""")
    Page<Vehicle> searchForWorkshop(@Param("workshopId") Long workshopId, @Param("customerId") Long customerId,
                                    @Param("includeArchived") boolean includeArchived,
                                    @Param("pattern") String pattern, Pageable pageable);
}
