package com.imechanic.back_project.common.logging;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

/**
 * Lleva el requestId y el usuario a las tareas en segundo plano (por ejemplo, el envío de correos),
 * para que sus logs se puedan relacionar con la petición que las originó.
 * Restaura el contexto anterior al terminar: con CallerRunsPolicy la tarea puede correr en el hilo de la petición.
 */
public class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable task) {
        Map<String, String> context = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            try {
                if (context != null) {
                    MDC.setContextMap(context);
                }
                task.run();
            } finally {
                if (previous != null) {
                    MDC.setContextMap(previous);
                } else {
                    MDC.clear();
                }
            }
        };
    }
}
