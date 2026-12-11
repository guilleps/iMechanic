package com.imechanic.back_project.catalog.service;

import com.imechanic.back_project.catalog.controller.request.ImportTemplateRequest;
import com.imechanic.back_project.catalog.controller.request.ServiceOfferingRequest;
import com.imechanic.back_project.catalog.controller.response.ServiceOfferingResponse;
import com.imechanic.back_project.catalog.controller.response.ServiceTemplateResponse;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;

import java.util.List;

/** Catálogo de servicios de un taller. */
public interface ServiceOfferingService {

    /** Filtros opcionales: null = sin filtrar. */
    List<ServiceOfferingResponse> list(Long workshopId, Boolean active, ServiceCategory category, String query);

    ServiceOfferingResponse get(Long workshopId, Long serviceId);

    ServiceOfferingResponse create(Long workshopId, ServiceOfferingRequest request);

    ServiceOfferingResponse update(Long workshopId, Long serviceId, ServiceOfferingRequest request);

    /** Un servicio inactivo no se puede agregar a órdenes nuevas. */
    ServiceOfferingResponse setActive(Long workshopId, Long serviceId, boolean active);

    /** Plantillas sugeridas, marcando las que el taller ya tiene. */
    List<ServiceTemplateResponse> listTemplates(Long workshopId);

    /** Copia una plantilla (nombre, categoría y checklist) al catálogo con el precio indicado. */
    ServiceOfferingResponse importTemplate(Long workshopId, Long templateId, ImportTemplateRequest request);

    /** Para otros módulos: el servicio si pertenece al taller. */
    ServiceOffering getEntity(Long workshopId, Long serviceId);
}
