package com.imechanic.back_project.flow;

import com.imechanic.back_project.support.Api;
import com.imechanic.back_project.support.Api.Session;
import com.imechanic.back_project.support.IntegrationTest;
import com.imechanic.back_project.support.RecordingEmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.imechanic.back_project.support.Api.id;
import static com.imechanic.back_project.support.Api.longAt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cuentas de clientes: registro propio, invitación del taller y garaje. */
@IntegrationTest
class CustomerAccountIntegrationTest {

    @Autowired
    private Api api;

    @Autowired
    private RecordingEmailService mail;

    @Test
    void customerRegistersAndManagesGarage() throws Exception {
        String email = Api.uniqueEmail("cliente");
        api.post(null, "/api/auth/register/customer", """
                        {"firstName":"Sofía","lastName":"Luna","email":"%s","password":"%s"}"""
                        .formatted(email, Api.PASSWORD))
                .andExpect(status().isCreated());
        // Sin confirmar no entra
        api.post(null, "/api/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, Api.PASSWORD))
                .andExpect(status().isUnauthorized());
        Session customer = api.confirm(mail.awaitToken(email, "account-confirmation"));

        api.get(customer, "/api/auth/me")
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.profile.firstName").value("Sofía"));

        String plate = Api.uniquePlate();
        long vehicleId = id(api.post(customer, "/api/customer/vehicles", """
                {"plate":"%s","brand":"Mazda","model":"3","year":2020,"type":"CAR"}""".formatted(plate))
                .andExpect(status().isCreated()));
        api.post(customer, "/api/customer/vehicles", """
                {"plate":"%s","brand":"Mazda","model":"3","type":"CAR"}""".formatted(plate))
                .andExpect(status().isConflict());
        api.post(customer, "/api/customer/vehicles", """
                {"plate":"QWE-987","type":"CAR"}""").andExpect(status().isBadRequest());

        // Retirarlo del garaje: otra persona (el nuevo dueño) puede registrarlo
        api.delete(customer, "/api/customer/vehicles/{id}", vehicleId).andExpect(status().isNoContent());
        api.get(customer, "/api/customer/vehicles").andExpect(jsonPath("$", hasSize(0)));
        Session buyer = registerCustomer(Api.uniqueEmail("comprador"));
        api.post(buyer, "/api/customer/vehicles", """
                        {"plate":"%s","brand":"Mazda","model":"3","type":"CAR"}""".formatted(plate))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(vehicleId));
    }

    @Test
    void invitedCustomerCanRegisterWithTheSameEmail() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Centro");
        String email = Api.uniqueEmail("cliente");
        long customerId = longAt(api.post(admin, "/api/workshop/customers", """
                {"firstName":"Raúl","lastName":"Mora","email":"%s"}""".formatted(email)), "$.customer.id");

        // En lugar de usar la invitación, se registra por su cuenta: se usa la misma cuenta y el mismo perfil
        api.post(null, "/api/auth/register/customer", """
                        {"firstName":"Intruso","lastName":"X","email":"%s","password":"%s"}"""
                        .formatted(email, Api.PASSWORD))
                .andExpect(status().isCreated());
        Session customer = api.confirm(mail.awaitToken(email, "account-confirmation"));
        api.get(customer, "/api/customer/profile")
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.firstName").value("Raúl"));
    }

    @Test
    void documentOfAnotherCustomerCannotBeClaimed() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Oeste");
        String document = Api.uniquePlate() + "11";
        api.post(admin, "/api/workshop/customers", """
                {"firstName":"Marta","lastName":"Gil","documentNumber":"%s"}""".formatted(document))
                .andExpect(status().isCreated());

        api.post(null, "/api/auth/register/customer", """
                        {"firstName":"Marta","lastName":"Gil","email":"%s","password":"%s","documentNumber":"%s"}"""
                        .formatted(Api.uniqueEmail("otra"), Api.PASSWORD, document))
                .andExpect(status().isConflict());
    }

    @Test
    void workshopFixesMistypedInvitationEmail() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Express");
        String wrong = Api.uniqueEmail("mal");
        long customerId = longAt(api.post(admin, "/api/workshop/customers", """
                {"firstName":"Iván","lastName":"Cruz","email":"%s"}""".formatted(wrong)), "$.customer.id");
        String oldToken = mail.awaitToken(wrong, "account-invitation");

        String right = Api.uniqueEmail("bien");
        api.post(admin, "/api/workshop/customers/{id}/invitation", "{\"email\":\"%s\"}".formatted(right), customerId)
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.email").value(right));
        // El enlace enviado al correo equivocado ya no sirve
        api.post(null, "/api/auth/activate", "{\"token\":\"%s\",\"password\":\"%s\"}".formatted(oldToken, Api.PASSWORD))
                .andExpect(status().is4xxClientError());
        Session customer = api.acceptInvitation(right);
        api.get(customer, "/api/customer/profile").andExpect(jsonPath("$.id").value(customerId));
        assertThat(mail.hasMail(wrong, "account-invitation")).isFalse();
    }

    private Session registerCustomer(String email) throws Exception {
        api.post(null, "/api/auth/register/customer", """
                        {"firstName":"Nuevo","lastName":"Dueño","email":"%s","password":"%s"}"""
                        .formatted(email, Api.PASSWORD))
                .andExpect(status().isCreated());
        return api.confirm(mail.awaitToken(email, "account-confirmation"));
    }
}
