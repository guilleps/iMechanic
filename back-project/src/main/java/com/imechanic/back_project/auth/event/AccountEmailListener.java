package com.imechanic.back_project.auth.event;

import com.imechanic.back_project.common.config.AsyncConfig;
import com.imechanic.back_project.common.mail.MailDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Envía los correos de cuenta:
 * <ul>
 *   <li>solo después del commit (si el registro falla, no sale ningún correo);</li>
 *   <li>en segundo plano (la petición no espera al SMTP);</li>
 *   <li>con reintentos ante fallos temporales del servidor de correo (ver {@link MailDispatcher}).</li>
 * </ul>
 * Si aun así falla, la persona puede pedir otro enlace con /api/auth/resend-confirmation.
 */
@Component
@RequiredArgsConstructor
public class AccountEmailListener {

    private final AccountEmails emails;
    private final MailDispatcher mailDispatcher;

    @Async(AsyncConfig.MAIL_EXECUTOR)
    @TransactionalEventListener
    public void onAccountEmailRequested(AccountEmailRequestedEvent event) {
        mailDispatcher.send(emails.build(event));
    }
}
