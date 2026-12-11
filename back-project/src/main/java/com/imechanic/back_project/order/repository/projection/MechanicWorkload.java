package com.imechanic.back_project.order.repository.projection;

/** Tareas abiertas (pendientes o en progreso) de un mecánico. */
public interface MechanicWorkload {

    Long getMechanicId();

    long getOpenTasks();
}
