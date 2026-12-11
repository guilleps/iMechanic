package com.imechanic.back_project.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Sesiones (app.auth.session.*).
 *
 * @param refreshExpiration la sesión se cierra tras este tiempo sin renovarse
 * @param reuseGrace        si un refresh token ya rotado se usa dentro de este margen se asume que son dos
 *                          pestañas renovando a la vez (no se cierra la sesión); después, se asume robo
 */
@ConfigurationProperties(prefix = "app.auth.session")
public record SessionProperties(@DefaultValue("P7D") Duration refreshExpiration,
                                @DefaultValue("PT30S") Duration reuseGrace) {
}
