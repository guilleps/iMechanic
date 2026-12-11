package com.imechanic.back_project.auth.service;

import com.imechanic.back_project.auth.controller.request.ActivateAccountRequest;
import com.imechanic.back_project.auth.controller.request.ChangePasswordRequest;
import com.imechanic.back_project.auth.controller.request.ConfirmAccountRequest;
import com.imechanic.back_project.auth.controller.request.EmailRequest;
import com.imechanic.back_project.auth.controller.request.LoginRequest;
import com.imechanic.back_project.auth.controller.request.ResetPasswordRequest;
import com.imechanic.back_project.auth.controller.response.CurrentUserResponse;
import com.imechanic.back_project.common.security.AuthenticatedUser;

/** Inicio y cierre de sesión, enlaces del correo y contraseña. */
public interface AuthService {

    AuthResult login(LoginRequest request, ClientInfo client);

    /** @throws com.imechanic.back_project.common.security.InvalidTokenException si el refresh token no es válido */
    AuthResult refresh(String refreshToken);

    /** Cierra la sesión del token de acceso y/o la del refresh token (cualquiera de los dos puede faltar). */
    void logout(AuthenticatedUser user, String refreshToken);

    /** Confirma el correo con el enlace y deja la sesión iniciada. */
    AuthResult confirm(ConfirmAccountRequest request, ClientInfo client);

    /** Acepta una invitación: fija la contraseña y deja la sesión iniciada. */
    AuthResult activate(ActivateAccountRequest request, ClientInfo client);

    /** Reenvía el enlace pendiente (confirmación o invitación) sin revelar si la cuenta existe. */
    void resendConfirmation(EmailRequest request);

    /** Envía el enlace para restablecer la contraseña sin revelar si la cuenta existe. */
    void forgotPassword(EmailRequest request);

    /** Fija la nueva contraseña y cierra todas las sesiones abiertas. */
    void resetPassword(ResetPasswordRequest request);

    CurrentUserResponse me(AuthenticatedUser user);

    /** Cambia la contraseña y cierra las demás sesiones. */
    void changePassword(AuthenticatedUser user, ChangePasswordRequest request);
}
