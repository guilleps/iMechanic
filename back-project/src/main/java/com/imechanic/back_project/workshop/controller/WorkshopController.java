package com.imechanic.back_project.workshop.controller;

import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.workshop.controller.request.WorkshopProfileRequest;
import com.imechanic.back_project.workshop.controller.response.WorkshopResponse;
import com.imechanic.back_project.workshop.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshop/profile")
@RequiredArgsConstructor
@Tag(name = "Taller", description = "Datos del taller (aparecen en las órdenes y comprobantes)")
public class WorkshopController {

    private final WorkshopService workshopService;

    @Operation(summary = "Ver los datos del taller")
    @GetMapping
    public WorkshopResponse get(@CurrentUser AuthenticatedUser user) {
        return workshopService.getProfile(user.workshopId());
    }

    @Operation(summary = "Actualizar los datos del taller", description = "Solo el administrador.")
    @PreAuthorize(Authorities.ADMIN)
    @PutMapping
    public WorkshopResponse update(@CurrentUser AuthenticatedUser user,
                                   @Valid @RequestBody WorkshopProfileRequest request) {
        return workshopService.updateProfile(user.workshopId(), request);
    }
}
