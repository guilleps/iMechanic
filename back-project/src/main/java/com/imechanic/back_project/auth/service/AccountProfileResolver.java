package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.common.security.Role;

import java.util.Optional;

/**
 * Busca el perfil de una cuenta. Lo implementan los módulos dueños de cada perfil (personal del taller,
 * clientes), así el módulo de autenticación no depende de ellos.
 */
public interface AccountProfileResolver {

    boolean supports(Role role);

    Optional<AccountProfile> findByUserId(Long userId);
}
