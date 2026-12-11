package com.imechanic.back_project.auth.entity;

import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.common.security.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Credenciales de acceso. Los datos de la persona viven en su perfil (staff_member o customer).
 * El estado solo cambia mediante sus métodos de negocio (no hay setters públicos).
 */
@Entity
@Table(name = "user_account")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** null mientras una invitación no se acepta. */
    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Registro propio (taller o cliente): queda pendiente hasta confirmar el correo. */
    public static UserAccount register(String email, String passwordHash, Role role) {
        UserAccount account = new UserAccount();
        account.email = email;
        account.passwordHash = passwordHash;
        account.role = role;
        account.status = AccountStatus.PENDING;
        return account;
    }

    /** Cuenta creada por un taller (personal o cliente): la persona elige su contraseña al aceptar. */
    public static UserAccount invite(String email, Role role) {
        UserAccount account = new UserAccount();
        account.email = email;
        account.role = role;
        account.status = AccountStatus.PENDING;
        return account;
    }

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public boolean hasPassword() {
        return passwordHash != null;
    }

    /** Invitación enviada que la persona aún no acepta. */
    public boolean isInvitationPending() {
        return status == AccountStatus.PENDING && passwordHash == null;
    }

    /** Corrige el correo de una invitación aún no aceptada (p. ej. se escribió mal). */
    public void changeInvitedEmail(String email) {
        if (!isInvitationPending()) {
            throw new IllegalStateException("La invitación ya fue aceptada");
        }
        this.email = email;
    }

    /** Un cliente invitado que se registra por su cuenta: fija su contraseña y aún debe confirmar el correo. */
    public void setPendingPassword(String passwordHash) {
        if (!isInvitationPending()) {
            throw new IllegalStateException("La cuenta ya tiene contraseña");
        }
        this.passwordHash = passwordHash;
    }

    /** El enlace del correo demuestra que la persona es dueña de la dirección. */
    public void confirmEmail() {
        if (status == AccountStatus.PENDING) {
            status = AccountStatus.ACTIVE;
        }
    }

    /** Acepta la invitación (o restablece la contraseña): fija la contraseña y confirma el correo. */
    public void setPasswordFromEmailLink(String passwordHash) {
        this.passwordHash = passwordHash;
        confirmEmail();
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void disable() {
        status = AccountStatus.DISABLED;
    }

    /** Reactiva una cuenta desactivada; si nunca aceptó la invitación vuelve a quedar pendiente. */
    public void enable() {
        if (status == AccountStatus.DISABLED) {
            status = passwordHash == null ? AccountStatus.PENDING : AccountStatus.ACTIVE;
        }
    }

    /** Nunca imprime el hash de la contraseña en logs. */
    @Override
    public String toString() {
        return "UserAccount[id=" + id + ", email=" + email + ", role=" + role + ", status=" + status + "]";
    }
}
