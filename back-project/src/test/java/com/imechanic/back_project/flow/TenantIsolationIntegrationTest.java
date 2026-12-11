package com.imechanic.back_project.flow;

import com.imechanic.back_project.support.Api;
import com.imechanic.back_project.support.Api.Session;
import com.imechanic.back_project.support.Api.Staff;
import com.imechanic.back_project.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.imechanic.back_project.support.Api.id;
import static com.imechanic.back_project.support.Api.longAt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cada taller es independiente: solo ve sus clientes y sus órdenes, aunque compartan cliente y vehículo. */
@IntegrationTest
class TenantIsolationIntegrationTest {

    @Autowired
    private Api api;

    @Test
    void workshopsShareCustomersButNotOrders() throws Exception {
        Workshop north = workshop("Taller Norte");
        Workshop south = workshop("Taller Sur");

        // El taller Norte registra al cliente y su vehículo, y abre una orden
        String email = Api.uniqueEmail("cliente");
        String document = Api.uniquePlate() + "77";
        long customerId = longAt(api.post(north.admin, "/api/workshop/customers", """
                {"firstName":"Elena","lastName":"Vega","email":"%s","documentNumber":"%s","phone":"955555555"}
                """.formatted(email, document)), "$.customer.id");
        String plate = Api.uniquePlate();
        long vehicleId = id(api.post(north.admin, "/api/workshop/customers/{id}/vehicles", """
                {"plate":"%s","brand":"Hyundai","model":"Accent","type":"CAR"}""".formatted(plate), customerId));
        long northOrder = id(api.post(north.admin, "/api/workshop/orders", """
                {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, north.serviceId)));

        // El taller Sur no ve al cliente, su vehículo ni la orden del Norte
        api.get(south.admin, "/api/workshop/customers/{id}", customerId).andExpect(status().isNotFound());
        api.get(south.admin, "/api/workshop/vehicles/{id}", vehicleId).andExpect(status().isNotFound());
        api.get(south.admin, "/api/workshop/orders/{id}", northOrder).andExpect(status().isNotFound());
        api.post(south.admin, "/api/workshop/orders/{id}/deliver", null, northOrder).andExpect(status().isNotFound());
        api.get(south.admin, "/api/workshop/customers").andExpect(jsonPath("$.totalElements").value(0));

        // Por placa encuentra el vehículo, pero del propietario solo ve el nombre
        api.get(south.admin, "/api/workshop/vehicles/plate/{plate}", plate.toLowerCase())
                .andExpect(jsonPath("$.ownerLinked").value(false))
                .andExpect(jsonPath("$.vehicle.owner.fullName").value("Elena Vega"))
                .andExpect(jsonPath("$.vehicle.owner.phone").isEmpty())
                .andExpect(jsonPath("$.vehicle.owner.email").isEmpty());

        // Registrar al mismo cliente (por documento) lo vincula sin duplicarlo
        api.post(south.admin, "/api/workshop/customers", """
                        {"firstName":"E","lastName":"V","documentNumber":"%s"}""".formatted(document.toLowerCase()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.existing").value(true))
                .andExpect(jsonPath("$.customer.id").value(customerId))
                .andExpect(jsonPath("$.customer.firstName").value("Elena"));

        // El Sur atiende el mismo vehículo cuando el Norte ya lo entregó... o aún no (cada taller tiene su orden)
        long southOrder = id(api.post(south.admin, "/api/workshop/orders", """
                {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, south.serviceId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ORD-0001")));
        api.get(south.admin, "/api/workshop/orders?vehicleId={id}", vehicleId)
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(southOrder));

        // El cliente ve las órdenes de ambos talleres
        Session customer = api.acceptInvitation(email);
        api.get(customer, "/api/customer/orders").andExpect(jsonPath("$.totalElements").value(2));

        // Un mecánico solo ve sus propias tareas
        long northTask = longAt(api.get(north.admin, "/api/workshop/orders/{id}", northOrder), "$.items[0].id");
        api.get(south.mechanic.session(), "/api/mechanic/tasks/{id}", northTask).andExpect(status().isNotFound());
        api.post(south.mechanic.session(), "/api/mechanic/tasks/{id}/start", null, northTask)
                .andExpect(status().isNotFound());
        api.get(north.mechanic.session(), "/api/mechanic/tasks/{id}", northTask).andExpect(status().isOk());
    }

    @Test
    void rolesOnlyReachTheirOwnArea() throws Exception {
        Workshop workshop = workshop("Taller Roles");
        Staff receptionist = api.addStaff(workshop.admin, "RECEPTIONIST");
        Session mechanic = workshop.mechanic.session();

        // Atención: opera clientes y órdenes, pero no administra personal, catálogo ni indicadores
        api.get(receptionist.session(), "/api/workshop/customers").andExpect(status().isOk());
        api.get(receptionist.session(), "/api/workshop/services").andExpect(status().isOk());
        api.get(receptionist.session(), "/api/workshop/staff").andExpect(status().isForbidden());
        api.post(receptionist.session(), "/api/workshop/services", """
                {"name":"X","category":"OTHER","basePrice":1}""").andExpect(status().isForbidden());
        api.put(receptionist.session(), "/api/workshop/profile", """
                {"name":"X","address":"Y","phone":"999999999"}""").andExpect(status().isForbidden());

        // Mecánico: solo su área
        api.get(mechanic, "/api/workshop/orders").andExpect(status().isForbidden());
        api.get(mechanic, "/api/customer/orders").andExpect(status().isForbidden());
        api.get(mechanic, "/api/mechanic/profile")
                .andExpect(jsonPath("$.workshopName").value("Taller Roles"))
                .andExpect(jsonPath("$.specialties[0].id").value(workshop.serviceId));

        // Administrador: no es mecánico ni cliente
        api.get(workshop.admin, "/api/mechanic/tasks").andExpect(status().isForbidden());
        api.get(workshop.admin, "/api/customer/vehicles").andExpect(status().isForbidden());

        // Sin sesión
        api.get(null, "/api/workshop/orders").andExpect(status().isUnauthorized());
        // Rutas no declaradas: denegadas
        api.get(workshop.admin, "/api/otra-cosa").andExpect(status().isForbidden());
    }

    @Test
    void staffCannotInviteAnotherAdmin() throws Exception {
        Workshop workshop = workshop("Taller Equipo");
        api.post(workshop.admin, "/api/workshop/staff", """
                        {"firstName":"Otro","lastName":"Admin","email":"%s","role":"WORKSHOP_ADMIN"}"""
                        .formatted(Api.uniqueEmail("admin2")))
                .andExpect(status().isBadRequest());
        long adminId = longAt(api.get(workshop.admin, "/api/auth/me"), "$.profile.profileId");
        api.post(workshop.admin, "/api/workshop/staff/{id}/disable", null, adminId).andExpect(status().isConflict());
    }

    private Workshop workshop(String name) throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), name);
        long serviceId = id(api.post(admin, "/api/workshop/services", """
                {"name":"Afinamiento","category":"MAINTENANCE","basePrice":180,"steps":["Bujías","Filtros"]}"""));
        Staff mechanic = api.addStaff(admin, "MECHANIC");
        api.put(admin, "/api/workshop/staff/{id}/specialties", "{\"serviceIds\":[" + serviceId + "]}", mechanic.id())
                .andExpect(status().isOk());
        return new Workshop(admin, mechanic, serviceId);
    }

    private record Workshop(Session admin, Staff mechanic, long serviceId) {
    }
}
