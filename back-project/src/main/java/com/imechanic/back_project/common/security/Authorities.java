package com.imechanic.back_project.common.security;

/** Expresiones de {@code @PreAuthorize} reutilizadas por los controladores. */
public final class Authorities {

    /** Solo el administrador del taller. */
    public static final String ADMIN = "hasRole('WORKSHOP_ADMIN')";

    /** Administrador o personal de atención (quienes registran clientes, vehículos y órdenes). */
    public static final String FRONT_DESK = "hasAnyRole('WORKSHOP_ADMIN', 'RECEPTIONIST')";

    private Authorities() {
    }
}
