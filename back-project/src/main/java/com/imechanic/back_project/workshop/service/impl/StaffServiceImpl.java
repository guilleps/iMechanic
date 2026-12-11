package com.imechanic.back_project.workshop.service.impl;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.service.AccountService;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.workshop.controller.request.StaffCreateRequest;
import com.imechanic.back_project.workshop.controller.request.StaffUpdateRequest;
import com.imechanic.back_project.workshop.controller.response.StaffResponse;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import com.imechanic.back_project.workshop.mapper.WorkshopMapper;
import com.imechanic.back_project.workshop.repository.StaffMemberRepository;
import com.imechanic.back_project.workshop.service.StaffService;
import com.imechanic.back_project.workshop.service.StaffUsageChecker;
import com.imechanic.back_project.workshop.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    /** El administrador se crea al registrar el taller; desde aquí solo se agrega el resto del personal. */
    private static final Set<Role> INVITABLE_ROLES = Set.of(Role.RECEPTIONIST, Role.MECHANIC);

    private final StaffMemberRepository staffRepository;
    private final WorkshopService workshopService;
    private final AccountService accountService;
    private final StaffUsageChecker usageChecker;
    private final WorkshopMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<StaffResponse> list(Long workshopId, Role role) {
        return staffRepository.findAllByWorkshop(workshopId, role).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StaffResponse get(Long workshopId, Long staffId) {
        return mapper.toResponse(getEntity(workshopId, staffId));
    }

    @Override
    @Transactional
    public StaffResponse create(Long workshopId, StaffCreateRequest request) {
        if (!INVITABLE_ROLES.contains(request.role())) {
            throw new InvalidRequestException("Solo puedes agregar personal de atención o mecánicos.");
        }
        Workshop workshop = workshopService.getEntity(workshopId);
        UserAccount account = accountService.invite(request.email(), request.role());
        StaffMember member = staffRepository.save(StaffMember.create(workshop, account,
                request.firstName().trim(), request.lastName().trim(), Texts.trimToNull(request.phone())));
        accountService.sendInvitation(account, member.getFullName(), workshop.getName());
        return mapper.toResponse(member);
    }

    @Override
    @Transactional
    public StaffResponse update(Long workshopId, Long staffId, StaffUpdateRequest request) {
        StaffMember member = getEntity(workshopId, staffId);
        member.update(request.firstName().trim(), request.lastName().trim(), Texts.trimToNull(request.phone()));
        return mapper.toResponse(member);
    }

    @Override
    @Transactional
    public StaffResponse disable(Long workshopId, Long staffId) {
        StaffMember member = getManageable(workshopId, staffId);
        long openTasks = usageChecker.countOpenAssignments(member.getId());
        if (openTasks > 0) {
            throw new BusinessRuleException("Tiene " + openTasks + " tarea(s) sin terminar. "
                    + "Reasígnalas a otro mecánico antes de desactivarlo.");
        }
        accountService.disable(member.getUser());
        return mapper.toResponse(member);
    }

    @Override
    @Transactional
    public StaffResponse enable(Long workshopId, Long staffId) {
        StaffMember member = getManageable(workshopId, staffId);
        accountService.enable(member.getUser());
        return mapper.toResponse(member);
    }

    @Override
    @Transactional
    public void delete(Long workshopId, Long staffId) {
        StaffMember member = getManageable(workshopId, staffId);
        if (usageChecker.hasActivity(member.getId())) {
            throw new BusinessRuleException("Ya participó en órdenes del taller. Desactívalo en lugar de eliminarlo.");
        }
        UserAccount account = member.getUser();
        // Sus especialidades se borran en cascada (ON DELETE CASCADE)
        staffRepository.delete(member);
        accountService.delete(account);
    }

    @Override
    @Transactional
    public void resendInvitation(Long workshopId, Long staffId) {
        StaffMember member = getEntity(workshopId, staffId);
        accountService.resendInvitation(member.getUser(), member.getFullName(), member.getWorkshop().getName());
    }

    @Override
    @Transactional(readOnly = true)
    public StaffMember getEntity(Long workshopId, Long staffId) {
        return staffRepository.findByIdAndWorkshopId(staffId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Personal no encontrado"));
    }

    /** El administrador no se desactiva ni se elimina desde aquí: el taller se quedaría sin quien lo gestione. */
    private StaffMember getManageable(Long workshopId, Long staffId) {
        StaffMember member = getEntity(workshopId, staffId);
        if (member.getRole() == Role.WORKSHOP_ADMIN) {
            throw new BusinessRuleException("La cuenta del administrador no se puede desactivar ni eliminar.");
        }
        return member;
    }
}
