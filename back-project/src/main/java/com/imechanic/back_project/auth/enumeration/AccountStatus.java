package com.imechanic.back_project.auth.enumeration;

/** Estado de la cuenta. Solo las cuentas ACTIVE pueden iniciar sesión. */
public enum AccountStatus {
    /** Falta confirmar el correo (registro propio) o aceptar la invitación (personal y clientes del taller). */
    PENDING,
    ACTIVE,
    /** Desactivada por el administrador del taller (personal que ya no trabaja allí). */
    DISABLED
}
