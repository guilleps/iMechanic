package com.imechanic.back_project.order.controller.response;

/**
 * Mecánico que se puede asignar a un servicio.
 *
 * @param openTasks tareas pendientes o en progreso (para repartir la carga)
 */
public record MechanicOptionResponse(Long id, String fullName, long openTasks) {
}
