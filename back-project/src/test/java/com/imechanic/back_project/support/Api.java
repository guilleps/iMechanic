package com.imechanic.back_project.support;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cliente HTTP de los tests: envía las cookies de sesión y el token CSRF, y arma los flujos de registro,
 * confirmación e invitación leyendo los enlaces de los correos capturados.
 */
@TestComponent
public class Api {

    public static final String PASSWORD = "clave1234";
    public static final String ACCESS_COOKIE = "imechanic_access";
    public static final String REFRESH_COOKIE = "imechanic_refresh";
    private static final String CSRF_COOKIE = "XSRF-TOKEN";
    private static final String CSRF_HEADER = "X-XSRF-TOKEN";
    private static final String CSRF_TOKEN = "token-csrf-de-pruebas";

    /** PNG mínimo válido (1x1). */
    public static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0x0D, 'I', 'H',
            'D', 'R', 0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0, 0x1F, 0x15, (byte) 0xC4, (byte) 0x89};

    /** Cookies de una sesión iniciada. */
    public record Session(Cookie access, Cookie refresh) {
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RecordingEmailService mail;

    public static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8) + "@test.pe";
    }

    public static String uniquePlate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }

    // ---------------------------------------------------------------- peticiones

    public ResultActions get(Session session, String url, Object... vars) throws Exception {
        return perform(session, request(HttpMethod.GET, url, vars), null);
    }

    public ResultActions post(Session session, String url, String json, Object... vars) throws Exception {
        return perform(session, request(HttpMethod.POST, url, vars), json);
    }

    public ResultActions put(Session session, String url, String json, Object... vars) throws Exception {
        return perform(session, request(HttpMethod.PUT, url, vars), json);
    }

    public ResultActions patch(Session session, String url, String json, Object... vars) throws Exception {
        return perform(session, request(HttpMethod.PATCH, url, vars), json);
    }

    public ResultActions delete(Session session, String url, Object... vars) throws Exception {
        return perform(session, request(HttpMethod.DELETE, url, vars), null);
    }

    public ResultActions upload(Session session, String url, byte[] content, Object... vars) throws Exception {
        MockMultipartHttpServletRequestBuilder builder = multipart(url, vars);
        builder.file(new MockMultipartFile("file", "foto.png", "image/png", content));
        return perform(session, builder, null);
    }

    private ResultActions perform(Session session, AbstractMockHttpServletRequestBuilder<?> builder, String json)
            throws Exception {
        // Como el frontend: la cookie XSRF-TOKEN y su valor en la cabecera. No se usa csrf() de
        // spring-security-test porque reemplaza el repositorio de tokens del filtro para todo el contexto.
        builder.cookie(new Cookie(CSRF_COOKIE, CSRF_TOKEN)).header(CSRF_HEADER, CSRF_TOKEN);
        if (session != null) {
            builder.cookie(session.access(), session.refresh());
        }
        if (json != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(builder);
    }

    // ---------------------------------------------------------------- flujos de cuenta

    /** Registra un taller con su administrador y confirma el correo: devuelve la sesión del administrador. */
    public Session registerWorkshop(String adminEmail, String workshopName) throws Exception {
        post(null, "/api/auth/register/workshop", """
                {"workshopName":"%s","taxId":"20123456789","address":"Av. Principal 123","workshopPhone":"987654321",
                 "firstName":"Ana","lastName":"Dueña","email":"%s","password":"%s"}
                """.formatted(workshopName, adminEmail, PASSWORD))
                .andExpect(status().isCreated());
        return confirm(mail.awaitToken(adminEmail, "account-confirmation"));
    }

    public Session confirm(String token) throws Exception {
        return sessionOf(post(null, "/api/auth/confirm", "{\"token\":\"" + token + "\"}")
                .andExpect(status().isOk())
                .andReturn());
    }

    /** Acepta la invitación que llegó a ese correo, creando la contraseña. */
    public Session acceptInvitation(String email) throws Exception {
        String token = mail.awaitToken(email, "account-invitation");
        return sessionOf(post(null, "/api/auth/activate",
                "{\"token\":\"" + token + "\",\"password\":\"" + PASSWORD + "\"}")
                .andExpect(status().isOk())
                .andReturn());
    }

    public Session login(String email) throws Exception {
        return sessionOf(post(null, "/api/auth/login",
                "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}")
                .andExpect(status().isOk())
                .andReturn());
    }

    /** Agrega personal (RECEPTIONIST o MECHANIC) y acepta su invitación. Devuelve su id y su sesión. */
    public Staff addStaff(Session admin, String role) throws Exception {
        String email = uniqueEmail(role.toLowerCase());
        long id = id(post(admin, "/api/workshop/staff", """
                {"firstName":"%s","lastName":"Prueba","email":"%s","phone":"999888777","role":"%s"}
                """.formatted(role.equals("MECHANIC") ? "Mario" : "Rosa", email, role))
                .andExpect(status().isCreated()));
        return new Staff(id, email, acceptInvitation(email));
    }

    public record Staff(long id, String email, Session session) {
    }

    // ---------------------------------------------------------------- respuestas

    public static Session sessionOf(MvcResult result) {
        Cookie access = result.getResponse().getCookie(ACCESS_COOKIE);
        Cookie refresh = result.getResponse().getCookie(REFRESH_COOKIE);
        if (access == null || refresh == null) {
            throw new AssertionError("La respuesta no inició sesión");
        }
        return new Session(access, refresh);
    }

    public static long id(ResultActions result) throws Exception {
        return longAt(result, "$.id");
    }

    public static long longAt(ResultActions result, String path) throws Exception {
        return ((Number) JsonPath.read(body(result), path)).longValue();
    }

    public static <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(body(result), path);
    }

    public static String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }
}
