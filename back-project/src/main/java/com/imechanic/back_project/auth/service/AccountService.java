package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.common.security.Role;

import java.util.Optional;

/** Alta y ciclo de vida de las cuentas; lo usan los módulos de talleres, personal y clientes. */
public interface AccountService {

    /**
     * Registro propio con contraseña; la cuenta queda pendiente de confirmar el correo.
     * Si el taller ya había invitado a ese correo como cliente, se reutiliza esa cuenta.
     *
     * @throws com.imechanic.back_project.common.exception.EmailAlreadyRegisteredException si el correo ya tiene cuenta
     */
    UserAccount registerWithPassword(String email, String rawPassword, Role role);

    /**
     * Cuenta creada por un taller; la persona elige su contraseña desde el correo de invitación.
     *
     * @throws com.imechanic.back_project.common.exception.EmailAlreadyRegisteredException si el correo ya tiene cuenta
     */
    UserAccount invite(String email, Role role);

    Optional<UserAccount> findByEmail(String email);

    /** Envía (tras el commit) el correo para confirmar la dirección. */
    void sendConfirmation(UserAccount account, String recipientName);

    /** Envía (tras el commit) la invitación para crear la contraseña. */
    void sendInvitation(UserAccount account, String recipientName, String workshopName);

    /** Reenvía la invitación si sigue pendiente y pasó el tiempo mínimo entre envíos. */
    void resendInvitation(UserAccount account, String recipientName, String workshopName);

    /**
     * Corrige el correo de una invitación pendiente y la envía a la nueva dirección. Los enlaces enviados al
     * correo anterior dejan de servir.
     *
     * @throws com.imechanic.back_project.common.exception.EmailAlreadyRegisteredException si el correo ya tiene cuenta
     */
    void changeInvitationEmail(UserAccount account, String newEmail, String recipientName, String workshopName);

    /** Desactiva la cuenta y cierra todas sus sesiones al instante. */
    void disable(UserAccount account);

    void enable(UserAccount account);

    void delete(UserAccount account);
}
