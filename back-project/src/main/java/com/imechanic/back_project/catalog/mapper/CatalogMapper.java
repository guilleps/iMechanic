package com.imechanic.back_project.catalog.mapper;

import com.imechanic.back_project.catalog.controller.response.ServiceOfferingResponse;
import com.imechanic.back_project.catalog.controller.response.ServiceSummaryResponse;
import com.imechanic.back_project.catalog.controller.response.ServiceTemplateResponse;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.entity.ServiceTemplate;
import org.springframework.stereotype.Component;

@Component
public class CatalogMapper {

    public ServiceOfferingResponse toResponse(ServiceOffering service) {
        return new ServiceOfferingResponse(service.getId(), service.getName(), service.getDescription(),
                service.getCategory(), service.getBasePrice(), service.isActive(), service.getSteps(),
                service.getCreatedAt(), service.getUpdatedAt());
    }

    public ServiceSummaryResponse toSummary(ServiceOffering service) {
        return new ServiceSummaryResponse(service.getId(), service.getName(), service.getCategory(),
                service.isActive());
    }

    public ServiceTemplateResponse toResponse(ServiceTemplate template, boolean imported) {
        return new ServiceTemplateResponse(template.getId(), template.getName(), template.getDescription(),
                template.getCategory(), template.getSteps(), imported);
    }
}
