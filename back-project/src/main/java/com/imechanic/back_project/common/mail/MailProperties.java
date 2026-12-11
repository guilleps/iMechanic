package com.imechanic.back_project.common.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Correos de la aplicación (app.mail.*). La conexión SMTP se configura con spring.mail.*.
 *
 * @param from  remitente, p. ej. "iMechanic &lt;no-reply@dominio&gt;"
 * @param retry reintentos ante fallos temporales del SMTP
 */
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(String from, Retry retry) {

    public MailProperties {
        from = from == null || from.isBlank() ? "iMechanic <no-reply@imechanic.local>" : from;
        retry = retry == null ? new Retry(3, Duration.ofSeconds(2), 2.0) : retry;
    }

    /**
     * @param maxRetries reintentos después del primer intento
     * @param delay      espera antes del primer reintento
     * @param multiplier factor de crecimiento de la espera (2s, 4s, 8s...)
     */
    public record Retry(long maxRetries, Duration delay, double multiplier) {
    }
}
