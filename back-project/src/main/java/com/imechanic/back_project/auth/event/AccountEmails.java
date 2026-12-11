package com.imechanic.back_project.auth.event;

import com.imechanic.back_project.common.config.AppProperties;
import com.imechanic.back_project.common.mail.EmailLayout;
import com.imechanic.back_project.common.mail.EmailMessage;
import com.imechanic.back_project.common.security.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.List;

/** Textos de los correos de cuenta. Los enlaces apuntan a páginas del frontend que reciben ?token=... */
@Component
@RequiredArgsConstructor
public class AccountEmails {

    static final String CONFIRM_PATH = "/auth/confirm";
    static final String ACTIVATE_PATH = "/auth/activate";
    static final String RESET_PATH = "/auth/reset-password";

    private final AppProperties appProperties;

    public EmailMessage build(AccountEmailRequestedEvent event) {
        return switch (event.purpose()) {
            case EMAIL_CONFIRMATION -> confirmation(event);
            case INVITATION -> invitation(event);
            case PASSWORD_RESET -> passwordReset(event);
        };
    }

    private EmailMessage confirmation(AccountEmailRequestedEvent event) {
        String link = link(CONFIRM_PATH, event.token());
        List<String> paragraphs = List.of(
                "Gracias por registrarte en iMechanic. Confirma tu correo para activar tu cuenta.");
        String footnote = "El enlace vence en " + describe(event.validity())
                + ". Si no creaste esta cuenta, ignora este correo.";
        return message("account-confirmation", event, "Confirma tu cuenta de iMechanic",
                "¡Hola, " + event.recipientName() + "!", paragraphs, "Confirmar mi cuenta", link, footnote);
    }

    private EmailMessage invitation(AccountEmailRequestedEvent event) {
        String link = link(ACTIVATE_PATH, event.token());
        String workshop = event.workshopName() == null ? "Un taller" : event.workshopName();
        boolean customer = event.role() == Role.CUSTOMER;
        String subject = customer
                ? workshop + " te registró en iMechanic"
                : "Te invitaron al equipo de " + workshop + " en iMechanic";
        List<String> paragraphs = customer
                ? List.of(workshop + " te registró como cliente en iMechanic.",
                "Crea tu contraseña para ver tus vehículos y seguir en línea el avance de cada servicio, "
                        + "con fotos y el detalle de lo realizado.")
                : List.of(workshop + " te agregó a su equipo como " + roleLabel(event.role()) + ".",
                "Crea tu contraseña para empezar a usar iMechanic.");
        String footnote = "El enlace vence en " + describe(event.validity())
                + ". Si no esperabas este correo, puedes ignorarlo.";
        return message("account-invitation", event, subject, "¡Hola, " + event.recipientName() + "!",
                paragraphs, "Crear mi contraseña", link, footnote);
    }

    private EmailMessage passwordReset(AccountEmailRequestedEvent event) {
        String link = link(RESET_PATH, event.token());
        List<String> paragraphs = List.of(
                "Recibimos una solicitud para restablecer la contraseña de tu cuenta de iMechanic.",
                "Al cambiarla se cerrarán las sesiones abiertas en otros dispositivos.");
        String footnote = "El enlace vence en " + describe(event.validity())
                + ". Si no lo pediste, ignora este correo: tu contraseña no cambiará.";
        return message("password-reset", event, "Restablece tu contraseña de iMechanic",
                "Hola, " + event.recipientName() + ":", paragraphs, "Crear nueva contraseña", link, footnote);
    }

    private EmailMessage message(String category, AccountEmailRequestedEvent event, String subject,
                                 String greeting, List<String> paragraphs, String button, String link,
                                 String footnote) {
        return new EmailMessage(category, event.email(), subject,
                EmailLayout.text(greeting, paragraphs, link, footnote),
                EmailLayout.html(greeting, paragraphs, button, link, footnote));
    }

    private String link(String path, String token) {
        return UriComponentsBuilder.fromUriString(appProperties.frontendLink(path))
                .queryParam("token", token)
                .build()
                .toUriString();
    }

    static String describe(Duration validity) {
        long hours = validity.toHours();
        if (hours >= 1) {
            return hours + (hours == 1 ? " hora" : " horas");
        }
        long minutes = Math.max(1, validity.toMinutes());
        return minutes + (minutes == 1 ? " minuto" : " minutos");
    }

    static String roleLabel(Role role) {
        return switch (role) {
            case WORKSHOP_ADMIN -> "administrador";
            case RECEPTIONIST -> "atención al cliente";
            case MECHANIC -> "mecánico";
            case CUSTOMER -> "cliente";
        };
    }
}
