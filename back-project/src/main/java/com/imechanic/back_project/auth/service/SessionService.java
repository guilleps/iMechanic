package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.common.security.SessionValidator;

/** Sesiones con refresh token rotativo. */
public interface SessionService extends SessionValidator {

    OpenedSession open(UserAccount account, ClientInfo client);

    /**
     * Cambia el refresh token por uno nuevo y extiende la sesión. Si se presenta un token ya rotado
     * (fuera del margen de gracia) se cierra la sesión: alguien más lo tiene.
     *
     * @throws com.imechanic.back_project.common.security.InvalidTokenException si no es válido
     */
    OpenedSession rotate(String refreshToken);

    void revoke(Long sessionId);

    void revokeByRefreshToken(String refreshToken);

    /** Cierra todas las sesiones (cuenta desactivada, contraseña restablecida). */
    void revokeAll(Long userId);

    /** Cierra las demás sesiones (cambio de contraseña desde una sesión abierta). */
    void revokeAllExcept(Long userId, Long sessionId);
}
