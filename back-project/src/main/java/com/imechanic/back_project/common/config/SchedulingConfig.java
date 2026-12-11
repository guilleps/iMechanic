package com.imechanic.back_project.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Tareas periódicas de mantenimiento (limpieza de sesiones y enlaces vencidos, rate limiting). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
