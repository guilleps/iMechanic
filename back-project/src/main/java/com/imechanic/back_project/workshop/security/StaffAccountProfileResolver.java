package com.imechanic.back_project.workshop.security;

import com.imechanic.back_project.auth.service.AccountProfile;
import com.imechanic.back_project.auth.service.AccountProfileResolver;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.workshop.repository.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Perfil del personal (administrador, atención o mecánico) para la sesión y /api/auth/me. */
@Component
@RequiredArgsConstructor
public class StaffAccountProfileResolver implements AccountProfileResolver {

    private final StaffMemberRepository staffRepository;

    @Override
    public boolean supports(Role role) {
        return role.isStaff();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountProfile> findByUserId(Long userId) {
        return staffRepository.findByUserId(userId)
                .map(member -> new AccountProfile(member.getId(), member.getFirstName(), member.getLastName(),
                        member.getWorkshop().getId(), member.getWorkshop().getName()));
    }
}
