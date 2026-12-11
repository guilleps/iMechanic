package com.imechanic.back_project.customer.security;

import com.imechanic.back_project.auth.service.AccountProfile;
import com.imechanic.back_project.auth.service.AccountProfileResolver;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Perfil de los clientes para la sesión y /api/auth/me (no pertenecen a un taller). */
@Component
@RequiredArgsConstructor
public class CustomerAccountProfileResolver implements AccountProfileResolver {

    private final CustomerRepository customerRepository;

    @Override
    public boolean supports(Role role) {
        return role == Role.CUSTOMER;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountProfile> findByUserId(Long userId) {
        return customerRepository.findByUserId(userId)
                .map(customer -> new AccountProfile(customer.getId(), customer.getFirstName(),
                        customer.getLastName(), null, null));
    }
}
