package com.imechanic.back_project.common.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Tokens JWT firmados con HMAC-SHA256 (com.auth0:java-jwt).
 * El sujeto es el id de la cuenta (no cambia aunque cambie su correo).
 */
@Service
public class JwtTokenService implements TokenService {

    static final String CLAIM_EMAIL = "email";
    static final String CLAIM_ROLE = "role";
    static final String CLAIM_WORKSHOP = "wid";
    static final String CLAIM_PROFILE = "pid";
    static final String CLAIM_SESSION = "sid";
    /** Tolerancia ante relojes levemente desfasados entre servidores. */
    private static final long LEEWAY_SECONDS = 5;

    private final JwtProperties properties;
    private final Clock clock;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtTokenService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.algorithm = Algorithm.HMAC256(properties.secret());
        this.verifier = ((JWTVerifier.BaseVerification) JWT.require(algorithm)
                .withIssuer(properties.issuer())
                .withClaimPresence(CLAIM_EMAIL)
                .withClaimPresence(CLAIM_ROLE)
                .withClaimPresence(CLAIM_PROFILE)
                .withClaimPresence(CLAIM_SESSION)
                .acceptLeeway(LEEWAY_SECONDS))
                .build(clock);
    }

    @Override
    public IssuedToken issue(AuthenticatedUser user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.accessExpiration());
        JWTCreator.Builder builder = JWT.create()
                .withIssuer(properties.issuer())
                .withSubject(user.userId().toString())
                .withClaim(CLAIM_EMAIL, user.email())
                .withClaim(CLAIM_ROLE, user.role().name())
                .withClaim(CLAIM_PROFILE, user.profileId())
                .withClaim(CLAIM_SESSION, user.sessionId())
                .withIssuedAt(now)
                .withNotBefore(now)
                .withExpiresAt(expiresAt)
                .withJWTId(UUID.randomUUID().toString());
        if (user.role().isStaff()) {
            builder.withClaim(CLAIM_WORKSHOP, user.workshopId());
        }
        return new IssuedToken(builder.sign(algorithm), expiresAt);
    }

    @Override
    public AuthenticatedUser verify(String token) {
        try {
            DecodedJWT jwt = verifier.verify(token);
            Claim workshop = jwt.getClaim(CLAIM_WORKSHOP);
            return new AuthenticatedUser(
                    Long.valueOf(jwt.getSubject()),
                    jwt.getClaim(CLAIM_EMAIL).asString(),
                    Role.valueOf(jwt.getClaim(CLAIM_ROLE).asString()),
                    workshop.isMissing() || workshop.isNull() ? null : workshop.asLong(),
                    jwt.getClaim(CLAIM_PROFILE).asLong(),
                    jwt.getClaim(CLAIM_SESSION).asLong());
        } catch (TokenExpiredException e) {
            throw new InvalidTokenException("Tu sesión expiró. Inicia sesión de nuevo.");
        } catch (JWTVerificationException | IllegalArgumentException | NullPointerException e) {
            // IllegalArgumentException / NullPointerException: sujeto no numérico, rol desconocido o claims vacíos
            throw new InvalidTokenException("El token de acceso no es válido.");
        }
    }
}
