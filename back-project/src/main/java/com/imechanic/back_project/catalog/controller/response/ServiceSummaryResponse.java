package com.imechanic.back_project.catalog.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;

/** Servicio en listas cortas (especialidades de un mecánico). */
public record ServiceSummaryResponse(Long id, String name, ServiceCategory category, boolean active) {
}
