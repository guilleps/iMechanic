package com.imechanic.back_project.order.enumeration;

/**
 * Estado de la orden. Mientras está activa se deriva de sus servicios; entregar y cancelar son acciones
 * explícitas.
 * <pre>
 * OPEN ──(un servicio se inicia)──▶ IN_PROGRESS ──(todos terminados)──▶ READY ──(entrega)──▶ DELIVERED
 *   └──(cancelación)──▶ CANCELLED          ◀──(se agrega un servicio)──┘
 * </pre>
 */
public enum OrderStatus {
    /** Registrada; ningún servicio empezó. */
    OPEN,
    /** Algún servicio empezó o terminó, pero no todos. */
    IN_PROGRESS,
    /** Todos los servicios terminados: el vehículo espera a su propietario. */
    READY,
    DELIVERED,
    CANCELLED;

    public boolean isActive() {
        return this == OPEN || this == IN_PROGRESS || this == READY;
    }
}
