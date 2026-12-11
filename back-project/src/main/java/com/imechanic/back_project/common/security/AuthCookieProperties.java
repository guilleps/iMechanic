package com.imechanic.back_project.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Cookies de sesión (app.auth.cookie.*). Ambas son HttpOnly: el JavaScript del frontend no puede leerlas.
 *
 * @param secure   solo por HTTPS (true en producción)
 * @param sameSite Lax o Strict; el frontend y la API deben compartir el dominio registrable
 * @param domain   dominio de la cookie (vacío = solo el host de la API)
 */
@ConfigurationProperties(prefix = "app.auth.cookie")
public record AuthCookieProperties(@DefaultValue("true") boolean secure,
                                   @DefaultValue("Lax") String sameSite,
                                   @DefaultValue("") String domain) {
}
