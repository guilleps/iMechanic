package com.imechanic.back_project.common.security;

import com.imechanic.back_project.common.exception.UnauthenticatedException;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

/**
 * Usuario autenticado por su token de acceso: lo que el resto de la aplicación sabe de quién llama.
 *
 * @param userId     id de la cuenta (user_account)
 * @param role       rol único del usuario
 * @param workshopId taller al que pertenece el personal; null para clientes
 * @param profileId  id del perfil según el rol: staff_member para el personal, customer para clientes
 * @param sessionId  sesión (refresh token) con la que se emitió el token
 */
public record AuthenticatedUser(Long userId, String email, Role role, Long workshopId, Long profileId,
                                Long sessionId) {

    public List<GrantedAuthority> authorities() {
        return List.of(role.authority());
    }

    /** Taller del personal. Los servicios del taller nunca reciben el id desde la URL: sale de aquí. */
    public Long workshopId() {
        if (workshopId == null) {
            throw new UnauthenticatedException("Tu cuenta no pertenece a un taller.");
        }
        return workshopId;
    }

    /** Id de staff_member del personal que llama. */
    public Long staffId() {
        if (!role.isStaff()) {
            throw new UnauthenticatedException("Tu cuenta no pertenece al personal de un taller.");
        }
        return profileId;
    }

    /** Id de customer del cliente que llama. */
    public Long customerId() {
        if (role != Role.CUSTOMER) {
            throw new UnauthenticatedException("Tu cuenta no es de cliente.");
        }
        return profileId;
    }

    public boolean isAdmin() {
        return role == Role.WORKSHOP_ADMIN;
    }
}
