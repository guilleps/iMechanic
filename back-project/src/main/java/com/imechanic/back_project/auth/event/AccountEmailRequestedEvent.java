package com.imechanic.back_project.auth.event;

import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import com.imechanic.back_project.common.security.Role;

import java.time.Duration;

/**
 * Hay que enviar un correo con un enlace de un solo uso.
 *
 * @param workshopName taller que invita (solo invitaciones; puede ser null)
 * @param role         rol de la cuenta (cambia el texto de la invitación)
 */
public record AccountEmailRequestedEvent(AccountTokenPurpose purpose, String email, String recipientName,
                                         String workshopName, Role role, String token, Duration validity) {

    /** El token es secreto: no se imprime en logs. */
    @Override
    public String toString() {
        return "AccountEmailRequestedEvent[purpose=" + purpose + ", email=" + email + "]";
    }
}
