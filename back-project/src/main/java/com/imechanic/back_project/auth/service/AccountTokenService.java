package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;

import java.time.Instant;
import java.util.Optional;

/** Enlaces de un solo uso enviados por correo. */
public interface AccountTokenService {

    /** Genera un enlace nuevo (invalida los anteriores del mismo tipo) y devuelve el token en claro. */
    String issue(UserAccount account, AccountTokenPurpose purpose);

    /**
     * Marca el token como usado y devuelve su cuenta.
     *
     * @throws com.imechanic.back_project.common.exception.InvalidAccountTokenException si no existe, ya se usó o venció
     */
    UserAccount consume(String rawToken, AccountTokenPurpose purpose);

    Optional<Instant> lastIssuedAt(Long userId, AccountTokenPurpose purpose);
}
