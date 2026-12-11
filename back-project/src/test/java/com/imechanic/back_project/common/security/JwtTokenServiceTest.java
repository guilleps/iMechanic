package com.imechanic.back_project.common.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenServiceTest {

    private static final String SECRET = "secreto-de-pruebas-de-al-menos-32-bytes-para-hmac";
    private static final Instant NOW = Instant.parse("2026-03-01T10:00:00Z");

    private final JwtProperties properties = new JwtProperties(SECRET, "imechanic-api", Duration.ofMinutes(15));

    @Test
    void issuesAndVerifiesAllClaims() {
        JwtTokenService service = new JwtTokenService(properties, Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticatedUser user = new AuthenticatedUser(1L, "a@test.pe", Role.MECHANIC, 2L, 3L, 4L);

        IssuedToken token = service.issue(user);

        assertThat(token.expiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
        assertThat(service.verify(token.value())).isEqualTo(user);
    }

    @Test
    void customerHasNoWorkshop() {
        JwtTokenService service = new JwtTokenService(properties, Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticatedUser customer = new AuthenticatedUser(5L, "c@test.pe", Role.CUSTOMER, null, 6L, 7L);

        AuthenticatedUser verified = service.verify(service.issue(customer).value());

        assertThat(verified.customerId()).isEqualTo(6L);
        assertThatThrownBy(verified::workshopId).isInstanceOf(RuntimeException.class);
    }

    @Test
    void rejectsExpiredAndForeignTokens() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "a@test.pe", Role.WORKSHOP_ADMIN, 2L, 3L, 4L);
        String token = new JwtTokenService(properties, Clock.fixed(NOW, ZoneOffset.UTC)).issue(user).value();

        JwtTokenService later = new JwtTokenService(properties, Clock.fixed(NOW.plus(Duration.ofMinutes(16)),
                ZoneOffset.UTC));
        assertThatThrownBy(() -> later.verify(token)).isInstanceOf(InvalidTokenException.class);

        JwtTokenService otherSecret = new JwtTokenService(
                new JwtProperties(SECRET + "-otro", "imechanic-api", Duration.ofMinutes(15)),
                Clock.fixed(NOW, ZoneOffset.UTC));
        assertThatThrownBy(() -> otherSecret.verify(token)).isInstanceOf(InvalidTokenException.class);
        assertThatThrownBy(() -> otherSecret.verify("no-es-un-jwt")).isInstanceOf(InvalidTokenException.class);
    }
}
