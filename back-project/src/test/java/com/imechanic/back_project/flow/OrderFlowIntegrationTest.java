package com.imechanic.back_project.flow;

import com.imechanic.back_project.support.Api;
import com.imechanic.back_project.support.Api.Session;
import com.imechanic.back_project.support.Api.Staff;
import com.imechanic.back_project.support.IntegrationTest;
import com.imechanic.back_project.support.RecordingEmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static com.imechanic.back_project.support.Api.id;
import static com.imechanic.back_project.support.Api.longAt;
import static com.imechanic.back_project.support.Api.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Recorrido completo: catálogo, personal, cliente, orden, trabajo del mecánico, entrega y portal del cliente. */
@IntegrationTest
class OrderFlowIntegrationTest {

    private static final String OIL_TEMPLATE = "Cambio de aceite y filtro";

    @Autowired
    private Api api;

    @Autowired
    private RecordingEmailService mail;

    @Test
    void fullOrderLifecycle() throws Exception {
        // ---- El administrador arma su catálogo y su equipo
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Norte");

        String templates = Api.body(api.get(admin, "/api/workshop/service-templates").andExpect(status().isOk()));
        List<Integer> oilTemplate = com.jayway.jsonpath.JsonPath.read(templates,
                "$[?(@.name == '" + OIL_TEMPLATE + "')].id");
        long oilId = id(api.post(admin, "/api/workshop/service-templates/{id}/import", "{\"basePrice\":120.00}",
                        oilTemplate.getFirst())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.steps", hasSize(4))));
        long washId = id(api.post(admin, "/api/workshop/services", """
                        {"name":"Lavado de motor","category":"OTHER","basePrice":30.00,"steps":[]}""")
                .andExpect(status().isCreated()));
        api.get(admin, "/api/workshop/service-templates")
                .andExpect(jsonPath("$[?(@.name == '" + OIL_TEMPLATE + "')].imported").value(true));

        Staff mechanic = api.addStaff(admin, "MECHANIC");
        Staff receptionist = api.addStaff(admin, "RECEPTIONIST");
        api.put(admin, "/api/workshop/staff/{id}/specialties", "{\"serviceIds\":[" + oilId + "," + washId + "]}",
                        mechanic.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // ---- Atención registra al cliente (con invitación al portal) y su vehículo
        String customerEmail = Api.uniqueEmail("cliente");
        long customerId = longAt(api.post(receptionist.session(), "/api/workshop/customers", """
                        {"firstName":"Carlos","lastName":"Ríos","email":"%s","documentNumber":"%s","phone":"912345678"}
                        """.formatted(customerEmail, Api.uniquePlate() + "99"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.existing").value(false))
                .andExpect(jsonPath("$.customer.accountStatus").value("PENDING")), "$.customer.id");
        String plate = Api.uniquePlate();
        long vehicleId = id(api.post(receptionist.session(), "/api/workshop/customers/{id}/vehicles", """
                        {"plate":"%s","brand":"Toyota","model":"Yaris","year":2018,"color":"Rojo","type":"CAR"}
                        """.formatted(plate.substring(0, 3) + "-" + plate.substring(3)), customerId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plate").value(plate)));

        // ---- Orden: el lavado sin mecánico se asigna solo al especialista
        ResultActions created = api.post(receptionist.session(), "/api/workshop/orders", """
                        {"vehicleId":%d,"description":"Ruido al frenar","mileage":45000,
                         "items":[{"serviceId":%d,"mechanicId":%d},{"serviceId":%d}]}
                        """.formatted(vehicleId, oilId, mechanic.id(), washId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ORD-0001"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.totalAmount").value(150.0))
                .andExpect(jsonPath("$.items[1].mechanic.id").value(mechanic.id()));
        long orderId = id(created);
        long oilTaskId = longAt(created, "$.items[0].id");
        long washTaskId = longAt(created, "$.items[1].id");

        api.post(receptionist.session(), "/api/workshop/orders", """
                        {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, washId))
                .andExpect(status().isConflict());

        // ---- El mecánico trabaja: los estados siempre van pendiente → en progreso → terminado
        Session mech = mechanic.session();
        api.get(mech, "/api/mechanic/tasks").andExpect(jsonPath("$", hasSize(2)));
        api.post(mech, "/api/mechanic/tasks/{id}/complete", null, oilTaskId).andExpect(status().isConflict());
        api.post(mech, "/api/mechanic/tasks/{id}/start", null, oilTaskId)
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.progress").value(0));
        api.get(receptionist.session(), "/api/workshop/orders/{id}", orderId)
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        api.post(mech, "/api/mechanic/tasks/{id}/complete", null, oilTaskId).andExpect(status().isConflict());
        List<Integer> stepIds = read(api.get(mech, "/api/mechanic/tasks/{id}", oilTaskId), "$.steps[*].id");
        for (Integer stepId : stepIds) {
            api.patch(mech, "/api/mechanic/tasks/{task}/steps/{step}", "{\"completed\":true}", oilTaskId, stepId)
                    .andExpect(status().isOk());
        }
        api.get(mech, "/api/mechanic/tasks/{id}", oilTaskId).andExpect(jsonPath("$.progress").value(95));
        api.post(mech, "/api/mechanic/tasks/{id}/complete", null, oilTaskId)
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.progress").value(100));

        // Lavado: sin checklist, con foto
        api.upload(mech, "/api/mechanic/tasks/{id}/evidences", Api.PNG, washTaskId).andExpect(status().isConflict());
        api.post(mech, "/api/mechanic/tasks/{id}/start", null, washTaskId).andExpect(jsonPath("$.progress").value(50));
        api.upload(mech, "/api/mechanic/tasks/{id}/evidences", "no es imagen".getBytes(), washTaskId)
                .andExpect(status().isBadRequest());
        api.upload(mech, "/api/mechanic/tasks/{id}/evidences", Api.PNG, washTaskId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contentType").value("image/png"))
                .andExpect(jsonPath("$.itemId").value(washTaskId));
        api.post(mech, "/api/mechanic/tasks/{id}/complete", null, washTaskId).andExpect(status().isOk());

        // ---- Orden lista: aviso al cliente, entrega
        api.get(receptionist.session(), "/api/workshop/orders/{id}", orderId)
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.progress").value(100))
                .andExpect(jsonPath("$.evidences", hasSize(1)));
        assertThat(mail.await(customerEmail, "order-ready").subject()).contains(plate);

        api.post(receptionist.session(), "/api/workshop/orders/{id}/cancel", "{\"reason\":\"x\"}", orderId)
                .andExpect(status().isConflict());
        api.post(receptionist.session(), "/api/workshop/orders/{id}/deliver", null, orderId)
                .andExpect(jsonPath("$.status").value("DELIVERED"));
        api.post(mech, "/api/mechanic/tasks/{id}/start", null, oilTaskId).andExpect(status().isConflict());

        List<String> events = read(api.get(admin, "/api/workshop/orders/{id}/timeline", orderId), "$[*].type");
        assertThat(events).containsExactly("CREATED", "ITEM_STARTED", "ITEM_COMPLETED", "ITEM_STARTED",
                "EVIDENCE_ADDED", "ITEM_COMPLETED", "READY", "DELIVERED");

        // ---- Indicadores del administrador
        api.get(admin, "/api/workshop/dashboard")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveredToday").value(1))
                .andExpect(jsonPath("$.revenueToday").value(150.0))
                .andExpect(jsonPath("$.customers").value(1))
                .andExpect(jsonPath("$.mechanics[0].id").value(mechanic.id()));
        api.get(receptionist.session(), "/api/workshop/dashboard").andExpect(status().isForbidden());

        // ---- El cliente acepta la invitación y ve su orden
        Session customer = api.acceptInvitation(customerEmail);
        api.get(customer, "/api/customer/orders")
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].workshopName").value("Taller Norte"));
        api.get(customer, "/api/customer/orders/{id}", orderId)
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.evidences", hasSize(1)));
        api.get(customer, "/api/customer/vehicles").andExpect(jsonPath("$[0].plate").value(plate));

        // Ya administra sus datos: el taller no puede editarlos
        api.put(receptionist.session(), "/api/workshop/customers/{id}", """
                        {"firstName":"Otro","lastName":"Nombre"}""", customerId)
                .andExpect(status().isConflict());
    }

    @Test
    void itemsCanBeAddedRemovedAndReassigned() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Sur");
        long brakesId = id(api.post(admin, "/api/workshop/services", """
                {"name":"Frenos","category":"REPAIR","basePrice":200.00,"steps":["Desmontar","Cambiar pastillas"]}"""));
        long washId = id(api.post(admin, "/api/workshop/services", """
                {"name":"Lavado","category":"OTHER","basePrice":25.50}"""));
        Staff first = api.addStaff(admin, "MECHANIC");
        Staff second = api.addStaff(admin, "MECHANIC");
        api.put(admin, "/api/workshop/staff/{id}/specialties", "{\"serviceIds\":[" + brakesId + "]}", first.id());
        api.put(admin, "/api/workshop/staff/{id}/specialties", "{\"serviceIds\":[" + washId + "]}", second.id());

        long customerId = longAt(api.post(admin, "/api/workshop/customers", """
                {"firstName":"Lucía","lastName":"Paz"}"""), "$.customer.id");
        long vehicleId = id(api.post(admin, "/api/workshop/customers/{id}/vehicles", """
                {"plate":"%s","brand":"Kia","model":"Rio","type":"CAR"}""".formatted(Api.uniquePlate()), customerId));
        // El segundo no tiene la especialidad de frenos
        api.post(admin, "/api/workshop/orders", """
                        {"vehicleId":%d,"items":[{"serviceId":%d,"mechanicId":%d}]}"""
                        .formatted(vehicleId, brakesId, second.id()))
                .andExpect(status().isConflict());
        ResultActions created = api.post(admin, "/api/workshop/orders", """
                {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, brakesId))
                .andExpect(status().isCreated());
        long orderId = id(created);
        long brakesItem = longAt(created, "$.items[0].id");

        // No se puede quitar el único servicio
        api.delete(admin, "/api/workshop/orders/{o}/items/{i}", orderId, brakesItem).andExpect(status().isConflict());
        ResultActions added = api.post(admin, "/api/workshop/orders/{id}/items", "{\"serviceId\":" + washId + "}",
                        orderId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(225.5))
                .andExpect(jsonPath("$.items[1].mechanic.id").value(second.id()));
        long washItem = longAt(added, "$.items[1].id");
        api.put(admin, "/api/workshop/orders/{o}/items/{i}/mechanic", "{\"mechanicId\":" + first.id() + "}",
                orderId, washItem).andExpect(status().isConflict());

        // Frenos terminados; quitar el lavado pendiente deja la orden lista
        api.post(first.session(), "/api/mechanic/tasks/{id}/start", null, brakesItem);
        for (Integer stepId : Api.<List<Integer>>read(
                api.get(first.session(), "/api/mechanic/tasks/{id}", brakesItem), "$.steps[*].id")) {
            api.patch(first.session(), "/api/mechanic/tasks/{t}/steps/{s}", "{\"completed\":true}", brakesItem, stepId);
        }
        api.post(first.session(), "/api/mechanic/tasks/{id}/complete", null, brakesItem).andExpect(status().isOk());
        api.get(admin, "/api/workshop/orders/{id}", orderId).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        api.delete(admin, "/api/workshop/orders/{o}/items/{i}", orderId, washItem)
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.totalAmount").value(200.0));

        // Agregar un servicio a una orden lista la devuelve a "en progreso"
        api.post(admin, "/api/workshop/orders/{id}/items", "{\"serviceId\":" + washId + "}", orderId)
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.readyAt").isEmpty());

        // Un mecánico con tareas abiertas no se puede desactivar
        api.post(admin, "/api/workshop/staff/{id}/disable", null, second.id()).andExpect(status().isConflict());
        // Ni eliminar a quien ya participó en órdenes
        api.delete(admin, "/api/workshop/staff/{id}", first.id()).andExpect(status().isConflict());
    }

    @Test
    void openOrderCanBeCancelled() throws Exception {
        Session admin = api.registerWorkshop(Api.uniqueEmail("admin"), "Taller Este");
        long serviceId = id(api.post(admin, "/api/workshop/services", """
                {"name":"Diagnóstico","category":"DIAGNOSTIC","basePrice":50}"""));
        Staff mechanic = api.addStaff(admin, "MECHANIC");
        api.put(admin, "/api/workshop/staff/{id}/specialties", "{\"serviceIds\":[" + serviceId + "]}", mechanic.id());
        long customerId = longAt(api.post(admin, "/api/workshop/customers", """
                {"firstName":"Pedro","lastName":"Soto"}"""), "$.customer.id");
        long vehicleId = id(api.post(admin, "/api/workshop/customers/{id}/vehicles", """
                {"plate":"%s","brand":"Nissan","model":"Sentra","type":"CAR"}""".formatted(Api.uniquePlate()),
                customerId));
        long orderId = id(api.post(admin, "/api/workshop/orders", """
                {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, serviceId)));

        api.post(admin, "/api/workshop/orders/{id}/deliver", null, orderId).andExpect(status().isConflict());
        api.post(admin, "/api/workshop/orders/{id}/cancel", "{\"reason\":\"El cliente desistió\"}", orderId)
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelReason").value("El cliente desistió"));
        api.get(mechanic.session(), "/api/mechanic/tasks").andExpect(jsonPath("$", hasSize(0)));
        // Cancelada, el vehículo puede abrir otra orden
        api.post(admin, "/api/workshop/orders", """
                {"vehicleId":%d,"items":[{"serviceId":%d}]}""".formatted(vehicleId, serviceId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ORD-0002"));
    }
}
