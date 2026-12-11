package com.imechanic.back_project.catalog.controller;

import com.imechanic.back_project.catalog.controller.request.ImportTemplateRequest;
import com.imechanic.back_project.catalog.controller.response.ServiceOfferingResponse;
import com.imechanic.back_project.catalog.controller.response.ServiceTemplateResponse;
import com.imechanic.back_project.catalog.service.ServiceOfferingService;
import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshop/service-templates")
@RequiredArgsConstructor
@PreAuthorize(Authorities.ADMIN)
@Tag(name = "Plantillas de servicios", description = "Servicios sugeridos con checklist para armar el catálogo")
public class ServiceTemplateController {

    private final ServiceOfferingService service;

    @Operation(summary = "Listar plantillas", description = "Marca las que el taller ya tiene en su catálogo.")
    @GetMapping
    public List<ServiceTemplateResponse> list(@CurrentUser AuthenticatedUser user) {
        return service.listTemplates(user.workshopId());
    }

    @Operation(summary = "Agregar una plantilla al catálogo", description = "Con el precio del taller.")
    @PostMapping("/{templateId}/import")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceOfferingResponse importTemplate(@CurrentUser AuthenticatedUser user,
                                                  @PathVariable Long templateId,
                                                  @Valid @RequestBody ImportTemplateRequest request) {
        return service.importTemplate(user.workshopId(), templateId, request);
    }
}
