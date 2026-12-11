package com.imechanic.back_project.common.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/** Envía los correos por SMTP con JavaMailSender (spring-boot-starter-mail). */
@Service
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties properties;

    @Override
    public void send(EmailMessage email) {
        MimeMessage message = mailSender.createMimeMessage();
        try {
            // multipart: versión HTML y versión de texto plano para clientes sin HTML
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(properties.from());
            helper.setTo(email.to());
            helper.setSubject(email.subject());
            helper.setText(email.text(), email.html());
        } catch (MessagingException e) {
            throw new MailPreparationException("No se pudo armar el correo " + email.category(), e);
        }
        mailSender.send(message);
    }
}
