package com.imechanic.back_project.support;

import com.imechanic.back_project.common.mail.EmailMessage;
import com.imechanic.back_project.common.mail.EmailService;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reemplaza al SMTP en los tests: guarda los correos enviados a cada dirección. */
public class RecordingEmailService implements EmailService {

    private static final Pattern TOKEN = Pattern.compile("[?&]token=([A-Za-z0-9_-]+)");

    private final Map<String, List<EmailMessage>> inbox = new ConcurrentHashMap<>();

    @Override
    public void send(EmailMessage email) {
        inbox.computeIfAbsent(email.to(), key -> new CopyOnWriteArrayList<>()).add(email);
    }

    /** Espera (se envían en segundo plano) el último correo de esa categoría y lo retira de la bandeja. */
    public EmailMessage await(String to, String category) {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(5));
        while (Instant.now().isBefore(deadline)) {
            Optional<EmailMessage> found = take(to, category);
            if (found.isPresent()) {
                return found.get();
            }
            sleep();
        }
        throw new AssertionError("No llegó el correo " + category + " a " + to);
    }

    /** Token del enlace del último correo de esa categoría. */
    public String awaitToken(String to, String category) {
        Matcher matcher = TOKEN.matcher(await(to, category).text());
        if (!matcher.find()) {
            throw new AssertionError("El correo " + category + " no tiene enlace con token");
        }
        return matcher.group(1);
    }

    public boolean hasMail(String to, String category) {
        return inbox.getOrDefault(to, List.of()).stream().anyMatch(m -> m.category().equals(category));
    }

    private Optional<EmailMessage> take(String to, String category) {
        List<EmailMessage> messages = inbox.getOrDefault(to, List.of());
        for (int i = messages.size() - 1; i >= 0; i--) {
            EmailMessage message = messages.get(i);
            if (message.category().equals(category)) {
                messages.remove(i);
                return Optional.of(message);
            }
        }
        return Optional.empty();
    }

    private static void sleep() {
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }
}
