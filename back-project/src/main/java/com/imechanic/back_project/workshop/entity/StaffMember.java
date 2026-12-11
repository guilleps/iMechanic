package com.imechanic.back_project.workshop.entity;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.common.security.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Persona que trabaja en un taller: su administrador, el personal de atención o un mecánico.
 * El rol y el estado (pendiente, activo, desactivado) son los de su cuenta.
 */
@Entity
@Table(name = "staff_member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StaffMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserAccount user;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(length = 20)
    private String phone;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static StaffMember create(Workshop workshop, UserAccount user, String firstName, String lastName,
                                     String phone) {
        StaffMember member = new StaffMember();
        member.workshop = workshop;
        member.user = user;
        member.update(firstName, lastName, phone);
        return member;
    }

    public void update(String firstName, String lastName, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }

    public Role getRole() {
        return user.getRole();
    }

    public boolean isActive() {
        return user.isActive();
    }

    public boolean isMechanic() {
        return getRole() == Role.MECHANIC;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
