package com.imechanic.back_project.order.event;

import com.imechanic.back_project.common.mail.EmailLayout;
import com.imechanic.back_project.common.mail.EmailMessage;
import org.springframework.stereotype.Component;

import java.util.List;

/** Textos de los correos de órdenes. */
@Component
public class OrderEmails {

    public EmailMessage ready(OrderReadyEvent event) {
        String subject = "Tu vehículo " + event.plate() + " está listo";
        String greeting = "¡Hola, " + event.customerName() + "!";
        List<String> paragraphs = List.of(
                event.workshopName() + " terminó todos los servicios de la orden " + event.orderCode()
                        + " de tu " + event.vehicleName() + " (" + event.plate() + ").",
                "Ya puedes pasar a recogerlo: " + event.workshopAddress() + ". Teléfono: " + event.workshopPhone()
                        + ".");
        String button = event.portalLink() == null ? null : "Ver el detalle";
        return new EmailMessage("order-ready", event.email(), subject,
                EmailLayout.text(greeting, paragraphs, event.portalLink(), null),
                EmailLayout.html(greeting, paragraphs, button, event.portalLink(), null));
    }
}
