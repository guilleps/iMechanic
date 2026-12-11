package com.imechanic.back_project.common.security;

/**
 * Comprueba en cada petición que la sesión del token siga abierta (no cerrada con logout, ni revocada
 * al desactivar la cuenta o cambiar la contraseña). La implementa el módulo de autenticación.
 */
public interface SessionValidator {

    boolean isActive(Long sessionId, Long userId);
}
