package com.imechanic.back_project.vehicle.service;

import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.BrandResponse;
import com.imechanic.back_project.vehicle.controller.response.ModelResponse;
import com.imechanic.back_project.vehicle.entity.VehicleDescription;

import java.util.List;

/** Catálogo de marcas y modelos. */
public interface VehicleCatalogService {

    List<BrandResponse> brands();

    List<ModelResponse> models(Long brandId);

    /** Resuelve marca y modelo: del catálogo si viene {@code modelId}, si no el texto escrito. */
    VehicleDescription describe(VehicleRequest request);
}
