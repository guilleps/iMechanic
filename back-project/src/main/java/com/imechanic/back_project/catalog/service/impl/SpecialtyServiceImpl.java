package com.imechanic.back_project.catalog.service.impl;

import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.catalog.controller.response.ServiceSummaryResponse;
import com.imechanic.back_project.catalog.entity.MechanicSpecialty;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.mapper.CatalogMapper;
import com.imechanic.back_project.catalog.repository.MechanicSpecialtyRepository;
import com.imechanic.back_project.catalog.repository.ServiceOfferingRepository;
import com.imechanic.back_project.catalog.service.SpecialtyService;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpecialtyServiceImpl implements SpecialtyService {

    private final MechanicSpecialtyRepository repository;
    private final ServiceOfferingRepository serviceRepository;
    private final StaffService staffService;
    private final CatalogMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceSummaryResponse> list(Long workshopId, Long mechanicId) {
        staffService.getEntity(workshopId, mechanicId);
        return repository.findAllByMechanic(mechanicId).stream()
                .map(specialty -> mapper.toSummary(specialty.getService()))
                .toList();
    }

    @Override
    @Transactional
    public List<ServiceSummaryResponse> replace(Long workshopId, Long mechanicId, Set<Long> serviceIds) {
        StaffMember mechanic = staffService.getEntity(workshopId, mechanicId);
        if (!mechanic.isMechanic()) {
            throw new InvalidRequestException("Solo los mecánicos tienen especialidades.");
        }
        List<ServiceOffering> services = serviceIds.isEmpty() ? List.of()
                : serviceRepository.findAllByIdInAndWorkshopId(serviceIds, workshopId);
        if (services.size() != serviceIds.size()) {
            throw new ResourceNotFoundException("Alguno de los servicios no existe en tu catálogo");
        }

        List<MechanicSpecialty> current = repository.findAllByMechanic(mechanicId);
        Set<Long> currentIds = current.stream().map(s -> s.getService().getId()).collect(Collectors.toSet());
        repository.deleteAll(current.stream().filter(s -> !serviceIds.contains(s.getService().getId())).toList());
        repository.saveAll(services.stream()
                .filter(service -> !currentIds.contains(service.getId()))
                .map(service -> MechanicSpecialty.of(mechanic, service))
                .toList());

        return services.stream()
                .sorted(Comparator.comparing(ServiceOffering::getName))
                .map(mapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isQualified(Long mechanicId, Long serviceId) {
        return repository.existsByMechanicIdAndServiceId(mechanicId, serviceId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffMember> findQualifiedMechanics(Long workshopId, Long serviceId) {
        return repository.findMechanicsFor(workshopId, serviceId, Role.MECHANIC, AccountStatus.ACTIVE);
    }
}
