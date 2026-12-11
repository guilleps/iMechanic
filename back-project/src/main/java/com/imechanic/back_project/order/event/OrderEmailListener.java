package com.imechanic.back_project.order.event;

import com.imechanic.back_project.common.config.AsyncConfig;
import com.imechanic.back_project.common.mail.MailDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Avisos por correo de las órdenes: después del commit y en segundo plano. */
@Component
@RequiredArgsConstructor
public class OrderEmailListener {

    private final OrderEmails emails;
    private final MailDispatcher mailDispatcher;

    @Async(AsyncConfig.MAIL_EXECUTOR)
    @TransactionalEventListener
    public void onOrderReady(OrderReadyEvent event) {
        mailDispatcher.send(emails.ready(event));
    }
}
