package com.imechanic.back_project.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.ZoneId;

/**
 * Datos generales de la aplicación (app.*).
 *
 * @param frontendUrl URL base del frontend (enlaces de los correos)
 * @param timeZone    zona horaria del negocio: define qué es "hoy" y "este mes" en el dashboard
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(@DefaultValue("http://localhost:4200") String frontendUrl,
                            @DefaultValue("America/Lima") ZoneId timeZone) {

    public AppProperties {
        frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    /** URL absoluta del frontend para una ruta que empieza con "/". */
    public String frontendLink(String path) {
        return frontendUrl + path;
    }
}
