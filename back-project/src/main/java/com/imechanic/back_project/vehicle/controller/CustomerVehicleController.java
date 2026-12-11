package com.imechanic.back_project.vehicle.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.VehicleResponse;
import com.imechanic.back_project.vehicle.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/vehicles")
@RequiredArgsConstructor
@Tag(name = "Mis vehículos (cliente)")
public class CustomerVehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "Listar mis vehículos")
    @GetMapping
    public List<VehicleResponse> list(@CurrentUser AuthenticatedUser user) {
        return vehicleService.listMine(user.customerId());
    }

    @Operation(summary = "Ver un vehículo")
    @GetMapping("/{vehicleId}")
    public VehicleResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId) {
        return vehicleService.getMine(user.customerId(), vehicleId);
    }

    @Operation(summary = "Registrar un vehículo")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@CurrentUser AuthenticatedUser user, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.createMine(user.customerId(), request);
    }

    @Operation(summary = "Editar un vehículo")
    @PutMapping("/{vehicleId}")
    public VehicleResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId,
                                  @Valid @RequestBody VehicleRequest request) {
        return vehicleService.updateMine(user.customerId(), vehicleId, request);
    }

    @Operation(summary = "Retirar de mi garaje",
            description = "Por ejemplo, si lo vendiste. El historial de órdenes se conserva.")
    @DeleteMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@CurrentUser AuthenticatedUser user, @PathVariable Long vehicleId) {
        vehicleService.archiveMine(user.customerId(), vehicleId);
    }
}
