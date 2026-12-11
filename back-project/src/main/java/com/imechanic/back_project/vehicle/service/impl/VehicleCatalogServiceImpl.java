package com.imechanic.back_project.vehicle.service.impl;

import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.BrandResponse;
import com.imechanic.back_project.vehicle.controller.response.ModelResponse;
import com.imechanic.back_project.vehicle.entity.VehicleDescription;
import com.imechanic.back_project.vehicle.entity.VehicleModel;
import com.imechanic.back_project.vehicle.mapper.VehicleMapper;
import com.imechanic.back_project.vehicle.repository.VehicleBrandRepository;
import com.imechanic.back_project.vehicle.repository.VehicleModelRepository;
import com.imechanic.back_project.vehicle.service.VehicleCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleCatalogServiceImpl implements VehicleCatalogService {

    private final VehicleBrandRepository brandRepository;
    private final VehicleModelRepository modelRepository;
    private final VehicleMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> brands() {
        return brandRepository.findAllByOrderByNameAsc().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModelResponse> models(Long brandId) {
        return modelRepository.findAllByBrandIdOrderByNameAsc(brandId).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleDescription describe(VehicleRequest request) {
        String color = Texts.trimToNull(request.color());
        if (request.modelId() != null) {
            VehicleModel model = modelRepository.findWithBrandById(request.modelId())
                    .orElseThrow(() -> new InvalidRequestException("El modelo elegido no existe en el catálogo."));
            return new VehicleDescription(model, model.getBrand().getName(), model.getName(), request.year(), color,
                    request.type());
        }
        String brand = Texts.trimToNull(request.brand());
        String model = Texts.trimToNull(request.model());
        if (brand == null || model == null) {
            throw new InvalidRequestException("Elige el modelo del catálogo o escribe la marca y el modelo.");
        }
        return new VehicleDescription(null, brand, model, request.year(), color, request.type());
    }
}
