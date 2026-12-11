package com.imechanic.back_project.common.mail;

import org.springframework.web.util.HtmlUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Plantilla HTML común de los correos (una tarjeta con título, párrafos y un botón opcional).
 * Todo el texto variable se escapa: un nombre con "&lt;script&gt;" no rompe ni inyecta nada.
 */
public final class EmailLayout {

    private static final String PRIMARY = "#2B4162";
    private static final String MUTED = "#5C6670";

    private EmailLayout() {
    }

    /**
     * @param paragraphs texto plano (se escapa)
     * @param buttonText texto del botón; null = sin botón
     * @param buttonUrl  enlace del botón
     * @param footnote   nota pequeña al final (se escapa); null = sin nota
     */
    public static String html(String title, List<String> paragraphs, String buttonText, String buttonUrl,
                              String footnote) {
        String body = paragraphs.stream()
                .map(p -> "<p style=\"margin:0 0 16px;line-height:1.6\">" + HtmlUtils.htmlEscape(p) + "</p>")
                .collect(Collectors.joining("\n"));
        String button = buttonText == null ? "" : """
                <p style="margin:8px 0 24px;text-align:center">
                  <a href="%1$s" style="display:inline-block;background:%2$s;color:#ffffff;text-decoration:none;
                     font-weight:bold;padding:12px 28px;border-radius:10px">%3$s</a>
                </p>
                <p style="margin:0 0 8px;font-size:13px;color:%4$s">Si el botón no funciona, copia esta dirección en tu navegador:</p>
                <p style="margin:0 0 16px;font-size:13px;word-break:break-all"><a href="%1$s" style="color:%2$s">%1$s</a></p>
                """.formatted(HtmlUtils.htmlEscape(buttonUrl), PRIMARY, HtmlUtils.htmlEscape(buttonText), MUTED);
        String note = footnote == null ? "" : "<p style=\"margin:16px 0 0;font-size:12px;color:" + MUTED + "\">"
                + HtmlUtils.htmlEscape(footnote) + "</p>";
        return """
                <!DOCTYPE html>
                <html lang="es">
                <body style="margin:0;padding:24px;background:#E0E0E2;font-family:Arial,Helvetica,sans-serif;color:#232C33">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0">
                    <tr><td align="center">
                      <table role="presentation" width="100%%" style="max-width:560px;background:#ffffff;border-radius:12px;padding:28px">
                        <tr><td>
                          <div style="font-size:18px;font-weight:bold;color:%s;margin-bottom:16px">iMechanic</div>
                          <h1 style="margin:0 0 16px;font-size:22px;color:#232C33">%s</h1>
                          %s
                          %s
                          %s
                        </td></tr>
                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(PRIMARY, HtmlUtils.htmlEscape(title), body, button, note);
    }

    /** Versión de texto plano con la misma información. */
    public static String text(String greeting, List<String> paragraphs, String link, String footnote) {
        StringBuilder text = new StringBuilder(greeting).append("\n\n");
        paragraphs.forEach(p -> text.append(p).append("\n\n"));
        if (link != null) {
            text.append(link).append("\n\n");
        }
        if (footnote != null) {
            text.append(footnote).append("\n\n");
        }
        return text.append("El equipo de iMechanic\n").toString();
    }
}
