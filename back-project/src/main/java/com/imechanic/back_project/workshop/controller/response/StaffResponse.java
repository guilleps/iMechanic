package com.imechanic.back_project.workshop.controller.response;

import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.common.security.Role;

import java.time.Instant;

/**
 * @param status PENDING mientras no acepte la invitación; DISABLED si fue desactivado
 */
public record StaffResponse(Long id, String firstName, String lastName, String fullName, String email,
                            String phone, Role role, AccountStatus status, Instant createdAt) {
}
