package com.imechanic.back_project.customer.repository;

import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.customer.entity.WorkshopCustomer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkshopCustomerRepository extends JpaRepository<WorkshopCustomer, Long> {

    boolean existsByWorkshopIdAndCustomerId(Long workshopId, Long customerId);

    long countByWorkshopId(Long workshopId);

    @Query("""
            select c from WorkshopCustomer wc join wc.customer c left join fetch c.user
            where wc.workshop.id = :workshopId and c.id = :customerId""")
    Optional<Customer> findCustomer(@Param("workshopId") Long workshopId, @Param("customerId") Long customerId);

    /** Clientes del taller; busca en nombre, documento, teléfono y correo. El orden va en la consulta: usar Pageable sin Sort. */
    @Query(value = """
            select c from WorkshopCustomer wc join wc.customer c left join fetch c.user u
            where wc.workshop.id = :workshopId
              and (:pattern is null
                   or lower(concat(c.firstName, ' ', c.lastName)) like :pattern
                   or lower(c.documentNumber) like :pattern
                   or c.phone like :pattern
                   or u.email like :pattern)
            order by c.firstName, c.lastName, c.id""",
            countQuery = """
            select count(c) from WorkshopCustomer wc join wc.customer c left join c.user u
            where wc.workshop.id = :workshopId
              and (:pattern is null
                   or lower(concat(c.firstName, ' ', c.lastName)) like :pattern
                   or lower(c.documentNumber) like :pattern
                   or c.phone like :pattern
                   or u.email like :pattern)""")
    Page<Customer> search(@Param("workshopId") Long workshopId, @Param("pattern") String pattern, Pageable pageable);
}
