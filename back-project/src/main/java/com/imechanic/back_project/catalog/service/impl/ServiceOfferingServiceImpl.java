package com.imechanic.back_project.catalog.service.impl;

import com.imechanic.back_project.catalog.controller.request.ImportTemplateRequest;
import com.imechanic.back_project.catalog.controller.request.ServiceOfferingRequest;
import com.imechanic.back_project.catalog.controller.response.ServiceOfferingResponse;
import com.imechanic.back_project.catalog.controller.response.ServiceTemplateResponse;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.entity.ServiceTemplate;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.catalog.mapper.CatalogMapper;
import com.imechanic.back_project.catalog.repository.ServiceOfferingRepository;
import com.imechanic.back_project.catalog.repository.ServiceTemplateRepository;
import com.imechanic.back_project.catalog.service.ServiceOfferingService;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.workshop.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceOfferingServiceImpl implements ServiceOfferingService {

    private final ServiceOfferingRepository repository;
    private final ServiceTemplateRepository templateRepository;
    private final WorkshopService workshopService;
    private final CatalogMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceOfferingResponse> list(Long workshopId, Boolean active, ServiceCategory category,
                                              String query) {
        return repository.search(workshopId, active, category, Texts.likePattern(query)).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceOfferingResponse get(Long workshopId, Long serviceId) {
        return mapper.toResponse(getEntity(workshopId, serviceId));
    }

    @Override
    @Transactional
    public ServiceOfferingResponse create(Long workshopId, ServiceOfferingRequest request) {
        String name = request.name().trim();
        ensureNameAvailable(workshopId, name);
        ServiceOffering service = ServiceOffering.create(workshopService.getEntity(workshopId), name,
                Texts.trimToNull(request.description()), request.category(), request.basePrice(),
                normalizeSteps(request.steps()));
        return mapper.toResponse(repository.save(service));
    }

    @Override
    @Transactional
    public ServiceOfferingResponse update(Long workshopId, Long serviceId, ServiceOfferingRequest request) {
        ServiceOffering service = getEntity(workshopId, serviceId);
        String name = request.name().trim();
        if (repository.existsByWorkshopIdAndNameAndIdNot(workshopId, name, serviceId)) {
            throw nameTaken(name);
        }
        // Las órdenes ya registradas guardaron su propia copia de nombre, precio y pasos: no cambian
        service.update(name, Texts.trimToNull(request.description()), request.category(), request.basePrice(),
                normalizeSteps(request.steps()));
        return mapper.toResponse(service);
    }

    @Override
    @Transactional
    public ServiceOfferingResponse setActive(Long workshopId, Long serviceId, boolean active) {
        ServiceOffering service = getEntity(workshopId, serviceId);
        service.setActive(active);
        return mapper.toResponse(service);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTemplateResponse> listTemplates(Long workshopId) {
        Set<String> owned = repository.findLowerCaseNames(workshopId);
        return templateRepository.findAllByOrderByCategoryAscNameAsc().stream()
                .map(template -> mapper.toResponse(template,
                        owned.contains(template.getName().toLowerCase(Locale.ROOT))))
                .toList();
    }

    @Override
    @Transactional
    public ServiceOfferingResponse importTemplate(Long workshopId, Long templateId, ImportTemplateRequest request) {
        ServiceTemplate template = templateRepository.findWithStepsById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Plantilla no encontrada"));
        ensureNameAvailable(workshopId, template.getName());
        ServiceOffering service = ServiceOffering.create(workshopService.getEntity(workshopId), template.getName(),
                template.getDescription(), template.getCategory(), request.basePrice(), template.getSteps());
        return mapper.toResponse(repository.save(service));
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceOffering getEntity(Long workshopId, Long serviceId) {
        return repository.findByIdAndWorkshopId(serviceId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado"));
    }

    private void ensureNameAvailable(Long workshopId, String name) {
        if (repository.existsByWorkshopIdAndName(workshopId, name)) {
            throw nameTaken(name);
        }
    }

    private static BusinessRuleException nameTaken(String name) {
        return new BusinessRuleException("Ya tienes un servicio llamado \"" + name + "\".");
    }

    private static List<String> normalizeSteps(List<String> steps) {
        return steps == null ? List.of() : steps.stream().map(String::trim).toList();
    }
}
