package com.imechanic.back_project.auth.security;

import com.imechanic.back_project.auth.repository.UserAccountRepository;
import com.imechanic.back_project.common.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Busca la cuenta por correo para el DaoAuthenticationProvider.
 * Una invitación sin aceptar no tiene contraseña: se trata como si la cuenta no existiera
 * (responde "correo o contraseña incorrectos" sin revelar nada).
 */
@Service
@RequiredArgsConstructor
public class AccountUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return repository.findByEmail(Texts.normalizeEmail(email))
                .filter(account -> account.hasPassword())
                .map(AccountPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta no encontrada"));
    }
}
