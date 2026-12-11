package com.imechanic.back_project.workshop.service;

/**
 * Uso del personal en las órdenes. Lo implementa el módulo de órdenes, así este módulo no depende de él.
 */
public interface StaffUsageChecker {

    /** ¿Creó o atendió alguna orden, o subió evidencias? Entonces no se borra (se perdería el historial). */
    boolean hasActivity(Long staffId);

    /** Tareas asignadas que aún no termina (pendientes o en progreso). */
    long countOpenAssignments(Long staffId);
}
