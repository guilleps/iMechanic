package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.entity.UserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** Reúne los {@link AccountProfileResolver} de todos los módulos. */
@Component
@RequiredArgsConstructor
public class AccountProfiles {

    private final List<AccountProfileResolver> resolvers;

    public AccountProfile of(UserAccount account) {
        return resolvers.stream()
                .filter(resolver -> resolver.supports(account.getRole()))
                .findFirst()
                .flatMap(resolver -> resolver.findByUserId(account.getId()))
                .orElseThrow(() -> new IllegalStateException("La cuenta " + account.getId() + " no tiene perfil"));
    }
}
