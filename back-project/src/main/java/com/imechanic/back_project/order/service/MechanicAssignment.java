package com.imechanic.back_project.order.service;

import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.catalog.entity.ServiceOffering;
import com.imechanic.back_project.catalog.service.SpecialtyService;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.order.controller.response.MechanicOptionResponse;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.repository.OrderItemRepository;
import com.imechanic.back_project.order.repository.projection.MechanicWorkload;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Elige y valida al mecánico de cada servicio según sus especialidades y su carga de trabajo. */
@Component
@RequiredArgsConstructor
public class MechanicAssignment {

    public static final List<ItemStatus> OPEN_TASK_STATUSES = List.of(ItemStatus.PENDING, ItemStatus.IN_PROGRESS);

    private final StaffService staffService;
    private final SpecialtyService specialtyService;
    private final OrderItemRepository itemRepository;

    /** Tareas abiertas por mecánico del taller. */
    public Map<Long, Long> workload(Long workshopId) {
        return itemRepository.countOpenTasksByMechanic(workshopId, OPEN_TASK_STATUSES, OrderStatus.CANCELLED)
                .stream()
                .collect(Collectors.toMap(MechanicWorkload::getMechanicId, MechanicWorkload::getOpenTasks));
    }

    /** Mecánicos activos para elegir (los que saben realizar el servicio, si se indica), con su carga. */
    public List<MechanicOptionResponse> options(Long workshopId, Long serviceId) {
        Map<Long, Long> load = workload(workshopId);
        if (serviceId != null) {
            return specialtyService.findQualifiedMechanics(workshopId, serviceId).stream()
                    .map(m -> new MechanicOptionResponse(m.getId(), m.getFullName(), load.getOrDefault(m.getId(), 0L)))
                    .toList();
        }
        return staffService.list(workshopId, Role.MECHANIC).stream()
                .filter(m -> m.status() == AccountStatus.ACTIVE)
                .map(m -> new MechanicOptionResponse(m.id(), m.fullName(), load.getOrDefault(m.id(), 0L)))
                .toList();
    }

    /** Para asignar los servicios de una orden: reparte teniendo en cuenta lo ya asignado en ella. */
    public Picker picker(Long workshopId) {
        return new Picker(workshopId, new HashMap<>(workload(workshopId)));
    }

    /** Valida un mecánico elegido a mano para el servicio. */
    public StaffMember validate(Long workshopId, Long mechanicId, ServiceOffering service) {
        StaffMember mechanic = staffService.getEntity(workshopId, mechanicId);
        if (!mechanic.isMechanic()) {
            throw new InvalidRequestException(mechanic.getFullName() + " no es mecánico.");
        }
        if (!mechanic.isActive()) {
            throw new BusinessRuleException(mechanic.getFullName() + " no tiene la cuenta activa.");
        }
        if (!specialtyService.isQualified(mechanic.getId(), service.getId())) {
            throw new BusinessRuleException(mechanic.getFullName() + " no tiene la especialidad \""
                    + service.getName() + "\".");
        }
        return mechanic;
    }

    public final class Picker {

        private final Long workshopId;
        private final Map<Long, Long> load;

        private Picker(Long workshopId, Map<Long, Long> load) {
            this.workshopId = workshopId;
            this.load = load;
        }

        /** El mecánico indicado (validado) o, si no se indica, el especialista con menos tareas abiertas. */
        public StaffMember resolve(ServiceOffering service, Long mechanicId) {
            StaffMember mechanic = mechanicId != null
                    ? validate(workshopId, mechanicId, service)
                    : leastBusy(service);
            load.merge(mechanic.getId(), 1L, Long::sum);
            return mechanic;
        }

        private StaffMember leastBusy(ServiceOffering service) {
            return specialtyService.findQualifiedMechanics(workshopId, service.getId()).stream()
                    .min(Comparator.comparingLong(m -> load.getOrDefault(m.getId(), 0L)))
                    .orElseThrow(() -> new BusinessRuleException("Ningún mecánico activo tiene la especialidad \""
                            + service.getName() + "\". Asígnala desde el personal del taller."));
        }
    }
}
