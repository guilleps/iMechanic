package com.imechanic.back_project.vehicle.service;

import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.VehicleLookupResponse;
import com.imechanic.back_project.vehicle.controller.response.VehicleResponse;
import com.imechanic.back_project.vehicle.entity.Vehicle;

import java.util.List;

public interface VehicleService {

    // ---- Personal del taller ----

    /** Vehículos de los clientes del taller; {@code customerId} filtra por propietario. */
    PageResponse<VehicleResponse> search(Long workshopId, Long customerId, String query, boolean includeArchived,
                                         int page, int size);

    /** Busca la placa en toda la plataforma (el vehículo puede venir de otro taller). */
    VehicleLookupResponse lookupByPlate(Long workshopId, String plate);

    VehicleResponse get(Long workshopId, Long vehicleId);

    /** Registra un vehículo a nombre de un cliente del taller. */
    VehicleResponse createForCustomer(Long workshopId, Long customerId, VehicleRequest request);

    /** Solo mientras el propietario no administre su propia cuenta. */
    VehicleResponse update(Long workshopId, Long vehicleId, VehicleRequest request);

    /** Cambio de propietario (vehículo vendido). */
    VehicleResponse transfer(Long workshopId, Long vehicleId, Long newOwnerId);

    // ---- Cliente ----

    List<VehicleResponse> listMine(Long customerId);

    VehicleResponse getMine(Long customerId, Long vehicleId);

    VehicleResponse createMine(Long customerId, VehicleRequest request);

    VehicleResponse updateMine(Long customerId, Long vehicleId, VehicleRequest request);

    /** Lo retira del garaje; su historial de órdenes se conserva. */
    void archiveMine(Long customerId, Long vehicleId);

    // ---- Para otros módulos ----

    /** El vehículo con su propietario (cualquier taller puede atender cualquier vehículo). */
    Vehicle getEntity(Long vehicleId);
}
