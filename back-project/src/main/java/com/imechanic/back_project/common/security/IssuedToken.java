package com.imechanic.back_project.common.security;

import java.time.Instant;

public record IssuedToken(String value, Instant expiresAt) {

    /** El token es secreto: no se imprime en logs. */
    @Override
    public String toString() {
        return "IssuedToken[expiresAt=" + expiresAt + "]";
    }
}
