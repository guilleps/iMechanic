package com.imechanic.back_project.catalog.controller.response;

import com.imechanic.back_project.catalog.enumeration.ServiceCategory;

import java.util.List;

/**
 * @param imported el taller ya tiene un servicio con ese nombre
 */
public record ServiceTemplateResponse(Long id, String name, String description, ServiceCategory category,
                                      List<String> steps, boolean imported) {
}
