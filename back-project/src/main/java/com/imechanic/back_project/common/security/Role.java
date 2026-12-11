package com.imechanic.back_project.common.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * Roles de la plataforma. Un usuario tiene un solo rol.
 * <ul>
 *   <li>{@link #WORKSHOP_ADMIN}: dueño o administrador del taller; gestiona todo el taller.</li>
 *   <li>{@link #RECEPTIONIST}: atención al cliente; registra clientes, vehículos y órdenes, y entrega vehículos.</li>
 *   <li>{@link #MECHANIC}: ejecuta los servicios asignados (inicia, marca pasos, sube evidencias, termina).</li>
 *   <li>{@link #CUSTOMER}: cliente; ve sus vehículos y el avance de sus órdenes en todos los talleres.</li>
 * </ul>
 */
public enum Role {
    WORKSHOP_ADMIN,
    RECEPTIONIST,
    MECHANIC,
    CUSTOMER;

    /** Personal de un taller (tiene workshopId). */
    public boolean isStaff() {
        return this != CUSTOMER;
    }

    public GrantedAuthority authority() {
        return new SimpleGrantedAuthority("ROLE_" + name());
    }
}
