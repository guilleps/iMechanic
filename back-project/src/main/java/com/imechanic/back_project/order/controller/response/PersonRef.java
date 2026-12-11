package com.imechanic.back_project.order.controller.response;

/** Persona del taller mencionada en una orden (quién la creó, quién atiende un servicio...). */
public record PersonRef(Long id, String fullName) {
}
