package com.imechanic.back_project.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Configuración del token de acceso (app.jwt.*). El secreto viene de JWT_SECRET y nunca se versiona.
 *
 * @param secret           clave HMAC-SHA256; mínimo 32 bytes
 * @param issuer           emisor que se firma y se exige al validar
 * @param accessExpiration vigencia del token de acceso (corta: la sesión se renueva con el refresh token)
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, String issuer, Duration accessExpiration) {

    private static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) debe tener al menos "
                    + MIN_SECRET_BYTES + " bytes. Genera uno con: openssl rand -base64 48");
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "imechanic-api";
        }
        if (accessExpiration == null || accessExpiration.isNegative() || accessExpiration.isZero()) {
            accessExpiration = Duration.ofMinutes(15);
        }
    }
}
