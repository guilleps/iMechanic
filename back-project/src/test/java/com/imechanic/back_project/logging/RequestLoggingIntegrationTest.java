package com.imechanic.back_project.logging;

import com.imechanic.back_project.support.Api;
import com.imechanic.back_project.support.Api.Session;
import com.imechanic.back_project.support.IntegrationTest;
import com.imechanic.back_project.support.RecordingEmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MvcResult;

import static com.imechanic.back_project.support.Api.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Los logs cuentan qué pasó en cada petición: quién llamó, qué se rechazó y por qué. */
@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingIntegrationTest {

    @Autowired
    private Api api;

    @Autowired
    private RecordingEmailService mail;

    /**
     * El caso real: el administrador invita a un cliente y abre la invitación en el mismo navegador.
     * Las cookies pasan a ser del cliente y las pantallas del taller reciben 403.
     */
    @Test
    void explainsForbiddenRequestsAfterTheBrowserSwitchesAccount(CapturedOutput output) throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Log");
        String email = Api.uniqueEmail("cliente");
        api.post(admin, "/api/workshop/customers", """
                {"firstName":"Luz","lastName":"Rojas","email":"%s"}""".formatted(email))
                .andExpect(status().isCreated());
        String token = mail.awaitToken(email, "account-invitation");

        // Activa la invitación llevando todavía las cookies del administrador (mismo navegador)
        MvcResult activation = api.post(admin, "/api/auth/activate",
                        "{\"token\":\"%s\",\"password\":\"%s\"}".formatted(token, Api.PASSWORD))
                .andExpect(status().isOk())
                .andReturn();
        Session customer = Api.sessionOf(activation);
        assertThat(output).contains("Invitación aceptada").contains("Este navegador cambia de cuenta");

        var forbidden = api.get(customer, "/api/workshop/dashboard")
                .andExpect(status().isForbidden())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.requestId").exists());
        String requestId = read(forbidden, "$.requestId");

        assertThat(output)
                .contains("403 Acceso denegado en GET /api/workshop/dashboard: la sesión es de [user=")
                .contains("CUSTOMER] y se requiere rol RECEPTIONIST o WORKSHOP_ADMIN")
                .contains("GET /api/workshop/dashboard -> 403")
                .contains("[req=" + requestId + " user=");
    }

    @Test
    void logsValidationErrorsWithoutValues(CapturedOutput output) throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Validación");
        api.post(admin, "/api/workshop/customers", "{\"firstName\":\"\",\"lastName\":\"secreto-no-va-al-log\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.requestId").exists());

        assertThat(output)
                .contains("400 Validación fallida en POST /api/workshop/customers")
                .contains("firstName")
                .doesNotContain("secreto-no-va-al-log");
    }

    @Test
    void logsWhyARequestHasNoSession(CapturedOutput output) throws Exception {
        api.get(null, "/api/workshop/dashboard").andExpect(status().isUnauthorized());
        assertThat(output).contains("401 en GET /api/workshop/dashboard: la petición no trae una sesión válida");
    }
}
