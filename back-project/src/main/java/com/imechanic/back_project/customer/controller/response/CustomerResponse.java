package com.imechanic.back_project.customer.controller.response;

import com.imechanic.back_project.auth.enumeration.AccountStatus;

import java.time.Instant;

/**
 * @param accountStatus estado de su cuenta en el portal; null si no tiene correo registrado
 * @param editable      el taller puede corregir sus datos (false cuando el cliente ya usa su cuenta)
 */
public record CustomerResponse(Long id, String firstName, String lastName, String fullName,
                               String documentNumber, String phone, String email, AccountStatus accountStatus,
                               boolean editable, Instant createdAt) {
}
