package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.entity.UserSession;

/** Sesión recién abierta o renovada, con su refresh token en claro (solo existe en memoria). */
public record OpenedSession(UserSession session, String refreshToken) {

    @Override
    public String toString() {
        return "OpenedSession[id=" + session.getId() + "]";
    }
}
