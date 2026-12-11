package com.imechanic.back_project.order.repository;

import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.repository.projection.MechanicWorkload;
import com.imechanic.back_project.order.repository.projection.ItemStatusCount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /** Orden de una tarea del mecánico (para bloquearla antes de tocar la tarea). */
    @Query("select i.order.id from OrderItem i where i.id = :itemId and i.mechanic.id = :mechanicId")
    Optional<Long> findOrderIdOfTask(@Param("itemId") Long itemId, @Param("mechanicId") Long mechanicId);

    /** Tareas abiertas del mecánico: primero las que tiene en progreso, luego las pendientes por antigüedad. */
    @Query("""
            select i from OrderItem i join fetch i.order o join fetch o.vehicle
            where i.mechanic.id = :mechanicId and i.status in :statuses and o.status <> :excluded
            order by case when i.status = :first then 0 else 1 end, i.createdAt, i.id""")
    List<OrderItem> findOpenTasks(@Param("mechanicId") Long mechanicId,
                                  @Param("statuses") Collection<ItemStatus> statuses,
                                  @Param("first") ItemStatus first,
                                  @Param("excluded") OrderStatus excludedOrderStatus);

    /** Tareas terminadas, de la más reciente a la más antigua. El orden va en la consulta. */
    @Query(value = """
            select i from OrderItem i join fetch i.order o join fetch o.vehicle
            where i.mechanic.id = :mechanicId and i.status = :status
            order by i.completedAt desc, i.id desc""",
            countQuery = "select count(i) from OrderItem i where i.mechanic.id = :mechanicId and i.status = :status")
    Page<OrderItem> findTasksByStatus(@Param("mechanicId") Long mechanicId, @Param("status") ItemStatus status,
                                      Pageable pageable);

    @Query("""
            select i.mechanic.id as mechanicId, count(i) as openTasks from OrderItem i
            where i.order.workshop.id = :workshopId and i.status in :statuses and i.order.status <> :excluded
            group by i.mechanic.id""")
    List<MechanicWorkload> countOpenTasksByMechanic(@Param("workshopId") Long workshopId,
                                                    @Param("statuses") Collection<ItemStatus> statuses,
                                                    @Param("excluded") OrderStatus excludedOrderStatus);

    @Query("""
            select i.status as status, count(i) as total from OrderItem i
            where i.mechanic.id = :mechanicId and i.order.status <> :excluded
            group by i.status""")
    List<ItemStatusCount> countByStatusForMechanic(@Param("mechanicId") Long mechanicId,
                                                           @Param("excluded") OrderStatus excludedOrderStatus);

    @Query("""
            select count(i) from OrderItem i
            where i.mechanic.id = :mechanicId and i.status in :statuses and i.order.status <> :excluded""")
    long countOpenTasks(@Param("mechanicId") Long mechanicId, @Param("statuses") Collection<ItemStatus> statuses,
                        @Param("excluded") OrderStatus excludedOrderStatus);

    boolean existsByMechanicId(Long mechanicId);
}
