package com.imechanic.back_project.common.mail;

/**
 * Un correo listo para enviar: versión HTML y de texto plano (para clientes sin HTML).
 *
 * @param category identifica el tipo de correo en logs y tests (p. ej. "account-confirmation")
 */
public record EmailMessage(String category, String to, String subject, String text, String html) {

    /** El contenido puede llevar enlaces con tokens: no se imprime en logs. */
    @Override
    public String toString() {
        return "EmailMessage[category=" + category + ", to=" + to + "]";
    }
}
