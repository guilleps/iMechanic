package com.imechanic.back_project.vehicle.mapper;

import com.imechanic.back_project.customer.controller.response.CustomerSummaryResponse;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.customer.mapper.CustomerMapper;
import com.imechanic.back_project.vehicle.controller.response.BrandResponse;
import com.imechanic.back_project.vehicle.controller.response.ModelResponse;
import com.imechanic.back_project.vehicle.controller.response.VehicleResponse;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.vehicle.entity.VehicleBrand;
import com.imechanic.back_project.vehicle.entity.VehicleModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleMapper {

    private final CustomerMapper customerMapper;

    public VehicleResponse toResponse(Vehicle vehicle) {
        return toResponse(vehicle, customerMapper.toSummary(vehicle.getOwner()));
    }

    /** Para un taller que aún no atiende al propietario: solo su nombre. */
    public VehicleResponse toRestrictedResponse(Vehicle vehicle) {
        Customer owner = vehicle.getOwner();
        return toResponse(vehicle, new CustomerSummaryResponse(owner.getId(), owner.getFullName(), null, null, null));
    }

    public BrandResponse toResponse(VehicleBrand brand) {
        return new BrandResponse(brand.getId(), brand.getName());
    }

    public ModelResponse toResponse(VehicleModel model) {
        return new ModelResponse(model.getId(), model.getName());
    }

    private VehicleResponse toResponse(Vehicle vehicle, CustomerSummaryResponse owner) {
        return new VehicleResponse(vehicle.getId(), vehicle.getPlate(), vehicle.getBrand(), vehicle.getModel(),
                vehicle.getCatalogModel() == null ? null : vehicle.getCatalogModel().getId(), vehicle.getYear(),
                vehicle.getColor(), vehicle.getType(), vehicle.isActive(), owner, vehicle.getCreatedAt());
    }
}
