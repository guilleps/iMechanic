package com.imechanic.back_project.common.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Component;

/**
 * Envía con reintentos y espera creciente ante fallos temporales del servidor de correo.
 * Lo usan los listeners de eventos, que ya corren en segundo plano y después del commit.
 */
@Slf4j
@Component
@EnableConfigurationProperties(MailProperties.class)
public class MailDispatcher {

    private final EmailService emailService;
    private final RetryTemplate retryTemplate;

    public MailDispatcher(EmailService emailService, MailProperties properties) {
        this.emailService = emailService;
        MailProperties.Retry retry = properties.retry();
        // Solo se reintenta si el envío falló (conexión, servidor ocupado...). Un error de
        // credenciales o de armado del mensaje no se arregla reintentando.
        this.retryTemplate = new RetryTemplate(RetryPolicy.builder()
                .maxRetries(retry.maxRetries())
                .delay(retry.delay())
                .multiplier(retry.multiplier())
                .includes(MailSendException.class)
                .build());
    }

    /** No lanza excepciones: un correo que no sale no debe romper el flujo que lo pidió. */
    public void send(EmailMessage message) {
        try {
            retryTemplate.execute(() -> {
                emailService.send(message);
                return null;
            });
            log.info("Correo {} enviado a {}", message.category(), message.to());
        } catch (RetryException e) {
            log.error("No se pudo enviar el correo {} a {}", message.category(), message.to(), e.getCause());
        } catch (RuntimeException e) {
            log.error("No se pudo enviar el correo {} a {}", message.category(), message.to(), e);
        }
    }
}
