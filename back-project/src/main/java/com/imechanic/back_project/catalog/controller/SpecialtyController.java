package com.imechanic.back_project.catalog.controller;

import com.imechanic.back_project.catalog.controller.request.SpecialtiesRequest;
import com.imechanic.back_project.catalog.controller.response.ServiceSummaryResponse;
import com.imechanic.back_project.catalog.service.SpecialtyService;
import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshop/staff/{mechanicId}/specialties")
@RequiredArgsConstructor
@Tag(name = "Especialidades", description = "Servicios que cada mecánico sabe realizar")
public class SpecialtyController {

    private final SpecialtyService specialtyService;

    @Operation(summary = "Ver las especialidades de un mecánico")
    @GetMapping
    public List<ServiceSummaryResponse> list(@CurrentUser AuthenticatedUser user, @PathVariable Long mechanicId) {
        return specialtyService.list(user.workshopId(), mechanicId);
    }

    @Operation(summary = "Definir las especialidades de un mecánico",
            description = "Solo el administrador. Reemplaza la lista completa; solo se le pueden asignar "
                    + "tareas de estos servicios.")
    @PreAuthorize(Authorities.ADMIN)
    @PutMapping
    public List<ServiceSummaryResponse> replace(@CurrentUser AuthenticatedUser user, @PathVariable Long mechanicId,
                                                @Valid @RequestBody SpecialtiesRequest request) {
        return specialtyService.replace(user.workshopId(), mechanicId, request.serviceIds());
    }
}
