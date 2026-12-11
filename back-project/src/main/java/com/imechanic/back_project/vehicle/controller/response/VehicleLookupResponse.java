package com.imechanic.back_project.vehicle.controller.response;

/**
 * Resultado de buscar una placa en toda la plataforma.
 *
 * @param ownerLinked el propietario ya es cliente del taller. Si no lo es, del propietario solo se muestra
 *                    el nombre; se vinculará al taller al registrar su orden.
 */
public record VehicleLookupResponse(VehicleResponse vehicle, boolean ownerLinked) {
}
