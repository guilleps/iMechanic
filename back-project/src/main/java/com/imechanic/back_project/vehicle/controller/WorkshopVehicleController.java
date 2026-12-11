package com.imechanic.back_project.vehicle.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.vehicle.controller.request.TransferVehicleRequest;
import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.VehicleLookupResponse;
import com.imechanic.back_project.vehicle.controller.response.VehicleResponse;
import com.imechanic.back_project.vehicle.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshop")
@RequiredArgsConstructor
@Tag(name = "Vehículos (taller)", description = "Administrador y personal de atención")
public class WorkshopVehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "Listar vehículos de los clientes del taller")
    @GetMapping("/vehicles")
    public PageResponse<VehicleResponse> search(
            @CurrentUser AuthenticatedUser user,
            @Parameter(description = "Placa, marca, modelo o propietario") @RequestParam(required = false) String q,
            @RequestParam(required = false) Long customerId,
            @Parameter(description = "Incluir los retirados por su propietario")
            @RequestParam(defaultValue = "false") boolean includeArchived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return vehicleService.search(user.workshopId(), customerId, q, includeArchived, page, size);
    }

    @Operation(summary = "Buscar por placa",
            description = "Busca en toda la plataforma: el vehículo puede haberse registrado en otro taller o por "
                    + "su propietario. Si el propietario no es cliente del taller, solo se muestra su nombre.")
    @ApiResponse(responseCode = "404", description = "La placa no está registrada")
    @GetMapping("/vehicles/plate/{plate}")
    public VehicleLookupResponse lookup(@CurrentUser AuthenticatedUser user, @PathVariable String plate) {
        return vehicleService.lookupByPlate(user.workshopId(), plate);
    }

    @Operation(summary = "Ver un vehículo")
    @GetMapping("/vehicles/{vehicleId}")
    public VehicleResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId) {
        return vehicleService.get(user.workshopId(), vehicleId);
    }

    @Operation(summary = "Registrar un vehículo de un cliente")
    @ApiResponse(responseCode = "409", description = "La placa ya está registrada")
    @PostMapping("/customers/{customerId}/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@CurrentUser AuthenticatedUser user, @PathVariable Long customerId,
                                  @Valid @RequestBody VehicleRequest request) {
        return vehicleService.createForCustomer(user.workshopId(), customerId, request);
    }

    @Operation(summary = "Corregir datos del vehículo",
            description = "Solo mientras el propietario no administre su propia cuenta.")
    @PutMapping("/vehicles/{vehicleId}")
    public VehicleResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId,
                                  @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(user.workshopId(), vehicleId, request);
    }

    @Operation(summary = "Cambiar el propietario", description = "Para vehículos vendidos.")
    @PutMapping("/vehicles/{vehicleId}/owner")
    public VehicleResponse transfer(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId,
                                    @Valid @RequestBody TransferVehicleRequest request) {
        return vehicleService.transfer(user.workshopId(), vehicleId, request.customerId());
    }
}
