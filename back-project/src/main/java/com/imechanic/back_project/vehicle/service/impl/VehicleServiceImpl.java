package com.imechanic.back_project.vehicle.service.impl;

import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.common.web.Pagination;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.customer.service.CustomerService;
import com.imechanic.back_project.vehicle.controller.request.VehicleRequest;
import com.imechanic.back_project.vehicle.controller.response.VehicleLookupResponse;
import com.imechanic.back_project.vehicle.controller.response.VehicleResponse;
import com.imechanic.back_project.vehicle.entity.Vehicle;
import com.imechanic.back_project.vehicle.entity.VehicleDescription;
import com.imechanic.back_project.vehicle.mapper.VehicleMapper;
import com.imechanic.back_project.vehicle.repository.VehicleRepository;
import com.imechanic.back_project.vehicle.service.VehicleCatalogService;
import com.imechanic.back_project.vehicle.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private static final int MIN_PLATE_LENGTH = 4;
    private static final int MAX_PLATE_LENGTH = 10;

    private final VehicleRepository repository;
    private final VehicleCatalogService catalogService;
    private final CustomerService customerService;
    private final VehicleMapper mapper;

    // ---------------------------------------------------------------- personal del taller

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> search(Long workshopId, Long customerId, String query,
                                                boolean includeArchived, int page, int size) {
        return PageResponse.of(repository.searchForWorkshop(workshopId, customerId, includeArchived,
                Texts.likePattern(query), Pagination.of(page, size, Sort.unsorted())), mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleLookupResponse lookupByPlate(Long workshopId, String plate) {
        Vehicle vehicle = repository.findByPlate(normalizePlate(plate))
                .orElseThrow(() -> new ResourceNotFoundException("No hay un vehículo registrado con esa placa"));
        boolean linked = customerService.isLinked(workshopId, vehicle.getOwner().getId());
        // Los datos de contacto de quien no es cliente del taller no se muestran
        return new VehicleLookupResponse(linked ? mapper.toResponse(vehicle) : mapper.toRestrictedResponse(vehicle),
                linked);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse get(Long workshopId, Long vehicleId) {
        return mapper.toResponse(getForWorkshop(workshopId, vehicleId));
    }

    @Override
    @Transactional
    public VehicleResponse createForCustomer(Long workshopId, Long customerId, VehicleRequest request) {
        Customer owner = customerService.getForWorkshop(workshopId, customerId);
        return mapper.toResponse(register(owner, request));
    }

    @Override
    @Transactional
    public VehicleResponse update(Long workshopId, Long vehicleId, VehicleRequest request) {
        Vehicle vehicle = getForWorkshop(workshopId, vehicleId);
        if (vehicle.getOwner().isSelfManaged()) {
            throw new BusinessRuleException("El propietario administra sus vehículos desde su cuenta.");
        }
        applyUpdate(vehicle, request);
        return mapper.toResponse(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponse transfer(Long workshopId, Long vehicleId, Long newOwnerId) {
        Vehicle vehicle = getEntity(vehicleId);
        Customer newOwner = customerService.getForWorkshop(workshopId, newOwnerId);
        if (vehicle.isOwnedBy(newOwner.getId())) {
            throw new BusinessRuleException("Ese cliente ya es el propietario.");
        }
        // Un taller no puede quitarle un vehículo en uso a alguien que no atiende
        if (vehicle.isActive() && !customerService.isLinked(workshopId, vehicle.getOwner().getId())) {
            throw new BusinessRuleException("El vehículo está a nombre de una persona que no es cliente de tu "
                    + "taller. Para cambiar el propietario, debe retirarlo de su cuenta.");
        }
        vehicle.transferTo(newOwner);
        return mapper.toResponse(vehicle);
    }

    // ---------------------------------------------------------------- cliente

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> listMine(Long customerId) {
        return repository.findAllByOwnerIdAndActiveTrueOrderByCreatedAtDesc(customerId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getMine(Long customerId, Long vehicleId) {
        return mapper.toResponse(getOwned(customerId, vehicleId));
    }

    @Override
    @Transactional
    public VehicleResponse createMine(Long customerId, VehicleRequest request) {
        return mapper.toResponse(register(customerService.getEntity(customerId), request));
    }

    @Override
    @Transactional
    public VehicleResponse updateMine(Long customerId, Long vehicleId, VehicleRequest request) {
        Vehicle vehicle = getOwned(customerId, vehicleId);
        applyUpdate(vehicle, request);
        return mapper.toResponse(vehicle);
    }

    @Override
    @Transactional
    public void archiveMine(Long customerId, Long vehicleId) {
        getOwned(customerId, vehicleId).archive();
    }

    // ---------------------------------------------------------------- para otros módulos

    @Override
    @Transactional(readOnly = true)
    public Vehicle getEntity(Long vehicleId) {
        return repository.findWithOwnerById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado"));
    }

    // ---------------------------------------------------------------- auxiliares

    /**
     * Alta por placa. Si la placa existe pero su propietario la retiró (vehículo vendido), pasa al nuevo
     * propietario; el historial de órdenes del anterior sigue siendo solo suyo.
     */
    private Vehicle register(Customer owner, VehicleRequest request) {
        String plate = normalizePlate(request.plate());
        VehicleDescription description = catalogService.describe(request);
        Optional<Vehicle> existing = repository.findByPlate(plate);
        if (existing.isEmpty()) {
            return repository.save(Vehicle.register(owner, plate, description));
        }
        Vehicle vehicle = existing.get();
        if (vehicle.isActive()) {
            throw new BusinessRuleException(vehicle.isOwnedBy(owner.getId())
                    ? "El vehículo con placa " + plate + " ya está registrado."
                    : "La placa " + plate + " ya está registrada a nombre de otra persona.");
        }
        vehicle.transferTo(owner);
        vehicle.update(plate, description);
        return vehicle;
    }

    private void applyUpdate(Vehicle vehicle, VehicleRequest request) {
        String plate = normalizePlate(request.plate());
        if (repository.existsByPlateAndIdNot(plate, vehicle.getId())) {
            throw new BusinessRuleException("La placa " + plate + " ya está registrada.");
        }
        vehicle.update(plate, catalogService.describe(request));
    }

    private Vehicle getForWorkshop(Long workshopId, Long vehicleId) {
        Vehicle vehicle = getEntity(vehicleId);
        if (!customerService.isLinked(workshopId, vehicle.getOwner().getId())) {
            throw new ResourceNotFoundException("Vehículo no encontrado");
        }
        return vehicle;
    }

    private Vehicle getOwned(Long customerId, Long vehicleId) {
        Vehicle vehicle = repository.findByIdAndOwnerId(vehicleId, customerId)
                .filter(Vehicle::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado"));
        return vehicle;
    }

    private static String normalizePlate(String plate) {
        String normalized = Texts.normalizePlate(plate);
        if (normalized == null || normalized.length() < MIN_PLATE_LENGTH || normalized.length() > MAX_PLATE_LENGTH) {
            throw new InvalidRequestException("Ingresa una placa válida.");
        }
        return normalized;
    }
}
