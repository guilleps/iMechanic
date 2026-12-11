package com.imechanic.back_project.security;

import com.imechanic.back_project.support.Api;
import com.imechanic.back_project.support.Api.Session;
import com.imechanic.back_project.support.Api.Staff;
import com.imechanic.back_project.support.IntegrationTest;
import com.imechanic.back_project.support.MutableClock;
import com.imechanic.back_project.support.RecordingEmailService;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sesión en cookies HttpOnly, CSRF, renovación con detección de robo, bloqueo por intentos y cierre de sesión. */
@IntegrationTest
class AuthIntegrationTest {

    private static final String SERVICE_JSON = """
            {"name":"Revisión","category":"DIAGNOSTIC","basePrice":40}""";

    @Autowired
    private Api api;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RecordingEmailService mail;

    @Autowired
    private MutableClock clock;

    @AfterEach
    void resetClock() {
        clock.reset();
    }

    @Test
    void sessionCookiesAreHttpOnlyAndTokensNeverInBody() throws Exception {
        String email = Api.uniqueEmail("admin");
        api.registerWorkshop(email, "Taller Cookies");
        MvcResult login = api.post(null, "/api/auth/login",
                        "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email.toUpperCase(), Api.PASSWORD))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly(Api.ACCESS_COOKIE, true))
                .andExpect(cookie().httpOnly(Api.REFRESH_COOKIE, true))
                .andExpect(cookie().path(Api.REFRESH_COOKIE, "/api/auth"))
                .andExpect(jsonPath("$.role").value("WORKSHOP_ADMIN"))
                .andExpect(jsonPath("$.profile.workshopName").value("Taller Cookies"))
                .andReturn();
        String body = login.getResponse().getContentAsString();
        assertThat(body).doesNotContain(login.getResponse().getCookie(Api.ACCESS_COOKIE).getValue());
    }

    @Test
    void mutatingRequestsRequireCsrfToken() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller CSRF");

        mvc.perform(post("/api/workshop/services").cookie(admin.access(), admin.refresh())
                        .contentType(MediaType.APPLICATION_JSON).content(SERVICE_JSON))
                .andExpect(status().isForbidden());

        // Flujo real del frontend: pedir el token y devolverlo en la cabecera junto con la cookie
        MvcResult csrf = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        Cookie xsrfCookie = csrf.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrfCookie).isNotNull();
        assertThat(xsrfCookie.isHttpOnly()).isFalse();
        String maskedToken = JsonPath.read(csrf.getResponse().getContentAsString(), "$.token");

        mvc.perform(post("/api/workshop/services").cookie(admin.access(), admin.refresh(), xsrfCookie)
                        .header("X-XSRF-TOKEN", maskedToken)
                        .contentType(MediaType.APPLICATION_JSON).content(SERVICE_JSON))
                .andExpect(status().isCreated());
        // También vale el valor de la cookie tal cual (lo que envían axios y similares)
        mvc.perform(post("/api/workshop/services").cookie(admin.access(), admin.refresh(), xsrfCookie)
                        .header("X-XSRF-TOKEN", xsrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SERVICE_JSON.replace("Revisión", "Revisión 2")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/workshop/services").cookie(admin.access(), admin.refresh(), xsrfCookie)
                        .header("X-XSRF-TOKEN", "otro-valor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SERVICE_JSON.replace("Revisión", "Revisión 3")))
                .andExpect(status().isForbidden());
    }

    @Test
    void refreshRotatesTokenAndReuseClosesTheSession() throws Exception {
        String email = Api.uniqueEmail("admin");
        api.registerWorkshop(email, "Taller Refresh");
        Session first = api.login(email);

        Session second = Api.sessionOf(api.post(first, "/api/auth/refresh", null).andExpect(status().isOk())
                .andReturn());
        assertThat(second.refresh().getValue()).isNotEqualTo(first.refresh().getValue());

        // Dentro del margen (dos pestañas a la vez): el token viejo se rechaza pero la sesión sigue
        api.post(first, "/api/auth/refresh", null).andExpect(status().isUnauthorized());
        Session third = Api.sessionOf(api.post(second, "/api/auth/refresh", null).andExpect(status().isOk())
                .andReturn());

        // Pasado el margen, reutilizar un token ya rotado es señal de robo: se cierra la sesión
        clock.advance(Duration.ofMinutes(1));
        api.post(second, "/api/auth/refresh", null).andExpect(status().isUnauthorized());
        api.post(third, "/api/auth/refresh", null).andExpect(status().isUnauthorized());
        api.get(third, "/api/auth/me").andExpect(status().isUnauthorized());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        String email = Api.uniqueEmail("admin");
        api.registerWorkshop(email, "Taller Logout");
        Session session = api.login(email);
        api.post(session, "/api/auth/logout", null)
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge(Api.ACCESS_COOKIE, 0));
        api.get(session, "/api/auth/me").andExpect(status().isUnauthorized());
        api.post(session, "/api/auth/refresh", null).andExpect(status().isUnauthorized());
    }

    @Test
    void repeatedFailuresLockTheEmail() throws Exception {
        String email = Api.uniqueEmail("admin");
        api.registerWorkshop(email, "Taller Bloqueo");
        String wrong = "{\"email\":\"%s\",\"password\":\"incorrecta1\"}".formatted(email);
        for (int i = 0; i < 5; i++) {
            api.post(null, "/api/auth/login", wrong).andExpect(status().isUnauthorized());
        }
        api.post(null, "/api/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, Api.PASSWORD))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
        clock.advance(Duration.ofMinutes(16));
        api.login(email);
    }

    @Test
    void passwordResetClosesOtherSessions() throws Exception {
        String email = Api.uniqueEmail("admin");
        Session old = api.registerWorkshop(email, "Taller Reset");
        api.post(null, "/api/auth/password/forgot", "{\"email\":\"%s\"}".formatted(email))
                .andExpect(status().isAccepted());
        // Un correo desconocido recibe la misma respuesta (no revela qué cuentas existen)
        api.post(null, "/api/auth/password/forgot", "{\"email\":\"%s\"}".formatted(Api.uniqueEmail("nadie")))
                .andExpect(status().isAccepted());

        String token = mail.awaitToken(email, "password-reset");
        api.post(null, "/api/auth/password/reset", "{\"token\":\"%s\",\"password\":\"nueva12345\"}".formatted(token))
                .andExpect(status().isOk());
        api.post(null, "/api/auth/password/reset", "{\"token\":\"%s\",\"password\":\"otra12345\"}".formatted(token))
                .andExpect(status().is4xxClientError());

        api.get(old, "/api/auth/me").andExpect(status().isUnauthorized());
        api.post(null, "/api/auth/login", "{\"email\":\"%s\",\"password\":\"nueva12345\"}".formatted(email))
                .andExpect(status().isOk());
    }

    @Test
    void disabledStaffLosesAccessImmediately() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Personal");
        Staff receptionist = api.addStaff(admin, "RECEPTIONIST");
        api.get(receptionist.session(), "/api/workshop/customers").andExpect(status().isOk());

        api.post(admin, "/api/workshop/staff/{id}/disable", null, receptionist.id())
                .andExpect(jsonPath("$.status").value("DISABLED"));
        api.get(receptionist.session(), "/api/workshop/customers").andExpect(status().isUnauthorized());
        api.post(null, "/api/auth/login",
                        "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(receptionist.email(), Api.PASSWORD))
                .andExpect(status().isUnauthorized());

        api.post(admin, "/api/workshop/staff/{id}/enable", null, receptionist.id())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        api.login(receptionist.email());
    }
}
