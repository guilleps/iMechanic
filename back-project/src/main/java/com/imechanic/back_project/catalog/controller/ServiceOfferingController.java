package com.imechanic.back_project.catalog.controller;

import com.imechanic.back_project.catalog.controller.request.ServiceOfferingRequest;
import com.imechanic.back_project.catalog.controller.request.ServiceStatusRequest;
import com.imechanic.back_project.catalog.controller.response.ServiceOfferingResponse;
import com.imechanic.back_project.catalog.enumeration.ServiceCategory;
import com.imechanic.back_project.catalog.service.ServiceOfferingService;
import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshop/services")
@RequiredArgsConstructor
@Tag(name = "Servicios", description = "Catálogo de servicios del taller, con precio base y checklist")
public class ServiceOfferingController {

    private final ServiceOfferingService service;

    @Operation(summary = "Listar el catálogo")
    @GetMapping
    public List<ServiceOfferingResponse> list(
            @CurrentUser AuthenticatedUser user,
            @Parameter(description = "true: solo activos; false: solo inactivos; vacío: todos")
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) ServiceCategory category,
            @Parameter(description = "Busca en el nombre") @RequestParam(required = false) String q) {
        return service.list(user.workshopId(), active, category, q);
    }

    @Operation(summary = "Ver un servicio")
    @GetMapping("/{serviceId}")
    public ServiceOfferingResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long serviceId) {
        return service.get(user.workshopId(), serviceId);
    }

    @Operation(summary = "Crear un servicio", description = "Solo el administrador.")
    @PreAuthorize(Authorities.ADMIN)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceOfferingResponse create(@CurrentUser AuthenticatedUser user,
                                          @Valid @RequestBody ServiceOfferingRequest request) {
        return service.create(user.workshopId(), request);
    }

    @Operation(summary = "Editar un servicio",
            description = "Solo el administrador. No afecta a las órdenes ya registradas.")
    @PreAuthorize(Authorities.ADMIN)
    @PutMapping("/{serviceId}")
    public ServiceOfferingResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long serviceId,
                                          @Valid @RequestBody ServiceOfferingRequest request) {
        return service.update(user.workshopId(), serviceId, request);
    }

    @Operation(summary = "Activar o desactivar un servicio",
            description = "Solo el administrador. Un servicio inactivo no se ofrece en órdenes nuevas.")
    @PreAuthorize(Authorities.ADMIN)
    @PatchMapping("/{serviceId}/status")
    public ServiceOfferingResponse setStatus(@CurrentUser AuthenticatedUser user, @PathVariable Long serviceId,
                                             @Valid @RequestBody ServiceStatusRequest request) {
        return service.setActive(user.workshopId(), serviceId, request.active());
    }
}
