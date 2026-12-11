package com.imechanic.back_project.customer.repository;

import com.imechanic.back_project.customer.entity.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findByDocumentNumber(String documentNumber);

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findWithUserById(Long id);

    boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id);

    boolean existsByDocumentNumber(String documentNumber);
}
