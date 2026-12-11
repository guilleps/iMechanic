package com.imechanic.back_project.dashboard.controller;

import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.dashboard.controller.response.DashboardResponse;
import com.imechanic.back_project.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshop/dashboard")
@RequiredArgsConstructor
@Tag(name = "Indicadores", description = "Resumen del taller para el administrador")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Indicadores del taller",
            description = "Órdenes activas por estado, vehículos en el taller, entregas e ingresos de hoy y del "
                    + "mes, carga de cada mecánico y últimas órdenes.")
    @PreAuthorize(Authorities.ADMIN)
    @GetMapping
    public DashboardResponse get(@CurrentUser AuthenticatedUser user) {
        return dashboardService.get(user.workshopId());
    }
}
