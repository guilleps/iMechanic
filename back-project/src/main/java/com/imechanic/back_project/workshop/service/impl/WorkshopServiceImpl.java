package com.imechanic.back_project.workshop.service.impl;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.service.AccountService;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.workshop.controller.request.WorkshopProfileRequest;
import com.imechanic.back_project.workshop.controller.request.WorkshopRegisterRequest;
import com.imechanic.back_project.workshop.controller.response.WorkshopResponse;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import com.imechanic.back_project.workshop.mapper.WorkshopMapper;
import com.imechanic.back_project.workshop.repository.StaffMemberRepository;
import com.imechanic.back_project.workshop.repository.WorkshopRepository;
import com.imechanic.back_project.workshop.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final StaffMemberRepository staffRepository;
    private final AccountService accountService;
    private final WorkshopMapper mapper;

    @Override
    @Transactional
    public RegisterResponse register(WorkshopRegisterRequest request) {
        UserAccount account = accountService.registerWithPassword(request.email(), request.password(),
                Role.WORKSHOP_ADMIN);
        Workshop workshop = workshopRepository.save(Workshop.register(request.workshopName().trim(),
                Texts.trimToNull(request.taxId()), request.address().trim(), request.workshopPhone().trim()));
        StaffMember admin = staffRepository.save(StaffMember.create(workshop, account,
                request.firstName().trim(), request.lastName().trim(), null));
        accountService.sendConfirmation(account, admin.getFullName());
        return RegisterResponse.pendingConfirmation(account.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public WorkshopResponse getProfile(Long workshopId) {
        return mapper.toResponse(getEntity(workshopId));
    }

    @Override
    @Transactional
    public WorkshopResponse updateProfile(Long workshopId, WorkshopProfileRequest request) {
        Workshop workshop = getEntity(workshopId);
        workshop.updateProfile(request.name().trim(), Texts.trimToNull(request.taxId()), request.address().trim(),
                request.phone().trim());
        return mapper.toResponse(workshop);
    }

    @Override
    @Transactional(readOnly = true)
    public Workshop getEntity(Long workshopId) {
        return workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado"));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int takeNextOrderNumber(Long workshopId) {
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado"));
        return workshop.takeNextOrderNumber();
    }
}
