package com.imechanic.back_project.order.repository;

import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.repository.projection.OrderStatusCount;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    /** Bloquea la orden para modificarla (ver {@link ServiceOrder}). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from ServiceOrder o where o.id = :id and o.workshop.id = :workshopId")
    Optional<ServiceOrder> findForUpdate(@Param("id") Long id, @Param("workshopId") Long workshopId);

    @EntityGraph(attributePaths = {"workshop", "vehicle", "customer", "customer.user", "createdBy"})
    Optional<ServiceOrder> findByIdAndWorkshopId(Long id, Long workshopId);

    @EntityGraph(attributePaths = {"workshop", "vehicle", "customer", "customer.user", "createdBy"})
    Optional<ServiceOrder> findByIdAndCustomerId(Long id, Long customerId);

    Optional<ServiceOrder> findFirstByWorkshopIdAndVehicleIdAndStatusIn(Long workshopId, Long vehicleId,
                                                                        Collection<OrderStatus> statuses);

    /** Órdenes del taller con filtros opcionales. El orden va en la consulta: usar Pageable sin Sort. */
    @Query(value = """
            select o from ServiceOrder o join fetch o.workshop join fetch o.vehicle v join fetch o.customer c
            where o.workshop.id = :workshopId
              and (:status is null or o.status = :status)
              and (:vehicleId is null or v.id = :vehicleId)
              and (:customerId is null or c.id = :customerId)
              and (:plate is null or lower(v.plate) like :plate)
              and (:from is null or o.createdAt >= :from)
              and (:to is null or o.createdAt < :to)
            order by o.createdAt desc, o.id desc""",
            countQuery = """
            select count(o) from ServiceOrder o join o.vehicle v join o.customer c
            where o.workshop.id = :workshopId
              and (:status is null or o.status = :status)
              and (:vehicleId is null or v.id = :vehicleId)
              and (:customerId is null or c.id = :customerId)
              and (:plate is null or lower(v.plate) like :plate)
              and (:from is null or o.createdAt >= :from)
              and (:to is null or o.createdAt < :to)""")
    Page<ServiceOrder> search(@Param("workshopId") Long workshopId, @Param("status") OrderStatus status,
                              @Param("vehicleId") Long vehicleId, @Param("customerId") Long customerId,
                              @Param("plate") String platePattern, @Param("from") Instant from,
                              @Param("to") Instant to, Pageable pageable);

    @Query("""
            select o from ServiceOrder o join fetch o.workshop join fetch o.vehicle join fetch o.customer
            where o.workshop.id = :workshopId and o.status in :statuses
            order by o.createdAt""")
    List<ServiceOrder> findAllByWorkshopAndStatuses(@Param("workshopId") Long workshopId,
                                                    @Param("statuses") Collection<OrderStatus> statuses);

    /** Órdenes del cliente en todos los talleres. El orden va en la consulta: usar Pageable sin Sort. */
    @Query(value = """
            select o from ServiceOrder o join fetch o.workshop join fetch o.vehicle join fetch o.customer
            where o.customer.id = :customerId and (:status is null or o.status = :status)
            order by o.createdAt desc, o.id desc""",
            countQuery = """
            select count(o) from ServiceOrder o
            where o.customer.id = :customerId and (:status is null or o.status = :status)""")
    Page<ServiceOrder> findForCustomer(@Param("customerId") Long customerId, @Param("status") OrderStatus status,
                                       Pageable pageable);

    boolean existsByCreatedById(Long staffId);

    // ---------------------------------------------------------------- indicadores

    @Query("""
            select o.status as status, count(o) as total from ServiceOrder o
            where o.workshop.id = :workshopId group by o.status""")
    List<OrderStatusCount> countByStatus(@Param("workshopId") Long workshopId);

    @Query("""
            select count(o) from ServiceOrder o
            where o.workshop.id = :workshopId and o.status = :status
              and o.deliveredAt >= :from and o.deliveredAt < :to""")
    long countDelivered(@Param("workshopId") Long workshopId, @Param("status") OrderStatus delivered,
                        @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select coalesce(sum(o.totalAmount), 0) from ServiceOrder o
            where o.workshop.id = :workshopId and o.status = :status
              and o.deliveredAt >= :from and o.deliveredAt < :to""")
    BigDecimal sumDelivered(@Param("workshopId") Long workshopId, @Param("status") OrderStatus delivered,
                            @Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select count(distinct o.vehicle.id) from ServiceOrder o
            where o.workshop.id = :workshopId and o.status in :statuses""")
    long countVehiclesIn(@Param("workshopId") Long workshopId,
                         @Param("statuses") Collection<OrderStatus> statuses);
}
