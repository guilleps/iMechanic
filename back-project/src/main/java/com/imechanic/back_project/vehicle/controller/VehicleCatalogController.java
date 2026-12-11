package com.imechanic.back_project.vehicle.controller;

import com.imechanic.back_project.vehicle.controller.response.BrandResponse;
import com.imechanic.back_project.vehicle.controller.response.ModelResponse;
import com.imechanic.back_project.vehicle.service.VehicleCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-catalog")
@RequiredArgsConstructor
@Tag(name = "Catálogo de vehículos", description = "Marcas y modelos para elegir al registrar un vehículo")
public class VehicleCatalogController {

    private final VehicleCatalogService catalogService;

    @Operation(summary = "Listar marcas")
    @GetMapping("/brands")
    public List<BrandResponse> brands() {
        return catalogService.brands();
    }

    @Operation(summary = "Listar modelos de una marca")
    @GetMapping("/brands/{brandId}/models")
    public List<ModelResponse> models(@PathVariable Long brandId) {
        return catalogService.models(brandId);
    }
}
