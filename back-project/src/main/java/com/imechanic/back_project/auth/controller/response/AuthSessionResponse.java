package com.imechanic.back_project.auth.controller.response;

import com.imechanic.back_project.auth.service.AccountProfile;
import com.imechanic.back_project.common.security.Role;

import java.time.Instant;

/**
 * Sesión iniciada. Los tokens viajan en cookies HttpOnly; aquí solo van los datos para el frontend.
 *
 * @param accessExpiresAt  cuándo vence el token de acceso (renovar antes con POST /api/auth/refresh)
 * @param sessionExpiresAt cuándo se cierra la sesión si no se renueva
 */
public record AuthSessionResponse(Long userId, String email, Role role, AccountProfile profile,
                                  Instant accessExpiresAt, Instant sessionExpiresAt) {
}
