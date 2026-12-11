package com.imechanic.back_project.common.security;

/** Emite y valida tokens de acceso; aísla al resto del código de la librería JWT. */
public interface TokenService {

    IssuedToken issue(AuthenticatedUser user);

    /** @throws InvalidTokenException si la firma, el emisor o la vigencia no son válidos */
    AuthenticatedUser verify(String token);
}
