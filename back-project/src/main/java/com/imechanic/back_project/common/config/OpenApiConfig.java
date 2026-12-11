package com.imechanic.back_project.common.config;

import com.imechanic.back_project.common.security.AuthCookieService;
import com.imechanic.back_project.common.security.CurrentUser;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;

/**
 * Documentación de la API: /swagger-ui.html (interfaz) y /v3/api-docs (JSON).
 * Solo se publica en el perfil dev (ver application-dev.properties).
 */
@Configuration
public class OpenApiConfig {

    public static final String COOKIE_AUTH = "cookieAuth";
    private static final String PROBLEM_SCHEMA = "ProblemDetail";
    private static final String PROBLEM_JSON = "application/problem+json";

    static {
        // El usuario sale del token, no es un parámetro que el cliente envíe.
        SpringDocUtils.getConfig().addAnnotationsToIgnore(CurrentUser.class);
    }

    @Bean
    public OpenAPI imechanicOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("iMechanic API")
                        .version("1.0.0")
                        .description("""
                                API de iMechanic: talleres mecánicos, órdenes de servicio con checklist y \
                                seguimiento en línea para los clientes.

                                **Sesión:** inicia sesión con `POST /api/auth/login`; el navegador guarda las \
                                cookies HttpOnly y las envía solo. Para POST/PUT/PATCH/DELETE se exige la \
                                cabecera `X-XSRF-TOKEN` con el valor de la cookie `XSRF-TOKEN` \
                                (Swagger UI la agrega sola; si no existe, llama primero a `GET /api/auth/csrf`).

                                **Roles:** `WORKSHOP_ADMIN` y `RECEPTIONIST` usan `/api/workshop/**`, \
                                `MECHANIC` usa `/api/mechanic/**` y `CUSTOMER` usa `/api/customer/**`.

                                Los errores siguen el formato RFC 9457 (`application/problem+json`)."""))
                .components(new Components().addSecuritySchemes(COOKIE_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .name(AuthCookieService.ACCESS_COOKIE)
                        .description("Cookie HttpOnly que crea /api/auth/login")))
                // Por defecto todo exige sesión; los endpoints públicos lo anulan con @SecurityRequirements.
                .addSecurityItem(new SecurityRequirement().addList(COOKIE_AUTH));
    }

    /** Todas las respuestas de error (4xx/5xx) documentan el cuerpo ProblemDetail. */
    @Bean
    public OpenApiCustomizer problemDetailResponses() {
        return openApi -> {
            ModelConverters.getInstance().read(ProblemDetail.class)
                    .forEach((name, schema) -> openApi.getComponents().addSchemas(name, schema));
            Content problem = new Content().addMediaType(PROBLEM_JSON,
                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + PROBLEM_SCHEMA)));

            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation ->
                    operation.getResponses().forEach((code, response) -> {
                        if (code.startsWith("4") || code.startsWith("5")) {
                            response.setContent(problem);
                        }
                    })));
        };
    }
}
