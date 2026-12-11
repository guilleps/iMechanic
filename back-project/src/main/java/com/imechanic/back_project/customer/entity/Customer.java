package com.imechanic.back_project.customer.entity;

import com.imechanic.back_project.auth.entity.UserAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Cliente de la plataforma. Puede atenderse en varios talleres (ver {@link WorkshopCustomer}), pero cada taller
 * solo ve sus propias órdenes con él.
 */
@Entity
@Table(name = "customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Cuenta para el portal del cliente; null si el taller lo registró sin correo. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private UserAccount user;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    /** DNI, CE o RUC; único en la plataforma. */
    @Column(name = "document_number", unique = true, length = 20)
    private String documentNumber;

    @Column(length = 20)
    private String phone;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static Customer create(UserAccount user, String firstName, String lastName, String documentNumber,
                                  String phone) {
        Customer customer = new Customer();
        customer.user = user;
        customer.update(firstName, lastName, documentNumber, phone);
        return customer;
    }

    public void update(String firstName, String lastName, String documentNumber, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.documentNumber = documentNumber;
        this.phone = phone;
    }

    /** Asocia una cuenta (invitación) a un cliente que el taller registró sin correo. */
    public void attachAccount(UserAccount user) {
        if (this.user != null) {
            throw new IllegalStateException("El cliente ya tiene cuenta");
        }
        this.user = user;
    }

    /**
     * El cliente ya usa su cuenta (confirmó su correo): desde entonces solo él edita sus datos.
     * Antes, el taller que lo atiende puede corregirlos.
     */
    public boolean isSelfManaged() {
        return user != null && user.isActive();
    }

    public String getEmail() {
        return user == null ? null : user.getEmail();
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
