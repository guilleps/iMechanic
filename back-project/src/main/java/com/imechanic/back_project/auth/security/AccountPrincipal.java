package com.imechanic.back_project.auth.security;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.common.security.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Cuenta tal como la necesita Spring Security para validar el inicio de sesión. */
public record AccountPrincipal(Long id, String email, String passwordHash, Role role, AccountStatus status)
        implements UserDetails {

    public static AccountPrincipal from(UserAccount account) {
        return new AccountPrincipal(account.getId(), account.getEmail(), account.getPasswordHash(),
                account.getRole(), account.getStatus());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(role.authority());
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /** Desactivada por el taller. */
    @Override
    public boolean isAccountNonLocked() {
        return status != AccountStatus.DISABLED;
    }

    /** Correo confirmado. */
    @Override
    public boolean isEnabled() {
        return status == AccountStatus.ACTIVE;
    }

    /** Nunca imprime el hash de la contraseña en logs. */
    @Override
    public String toString() {
        return "AccountPrincipal[id=" + id + ", email=" + email + ", role=" + role + "]";
    }
}
