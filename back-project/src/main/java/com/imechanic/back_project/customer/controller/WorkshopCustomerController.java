package com.imechanic.back_project.customer.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.customer.controller.request.CustomerCreateRequest;
import com.imechanic.back_project.customer.controller.request.CustomerInvitationRequest;
import com.imechanic.back_project.customer.controller.request.CustomerUpdateRequest;
import com.imechanic.back_project.customer.controller.response.CustomerCreatedResponse;
import com.imechanic.back_project.customer.controller.response.CustomerResponse;
import com.imechanic.back_project.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshop/customers")
@RequiredArgsConstructor
@Tag(name = "Clientes del taller", description = "Administrador y personal de atención")
public class WorkshopCustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Buscar clientes del taller")
    @GetMapping
    public PageResponse<CustomerResponse> search(
            @CurrentUser AuthenticatedUser user,
            @Parameter(description = "Nombre, documento, teléfono o correo") @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return customerService.search(user.workshopId(), q, page, size);
    }

    @Operation(summary = "Ver un cliente")
    @GetMapping("/{customerId}")
    public CustomerResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long customerId) {
        return customerService.get(user.workshopId(), customerId);
    }

    @Operation(summary = "Registrar un cliente",
            description = "Si ya existe un cliente con ese correo o documento (atendido en otro taller o "
                    + "registrado por su cuenta), se vincula al taller sin duplicarlo ni cambiar sus datos.")
    @ApiResponse(responseCode = "201", description = "Cliente registrado o vinculado")
    @ApiResponse(responseCode = "409", description = "Ya es cliente del taller, o el correo/documento no coinciden")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerCreatedResponse create(@CurrentUser AuthenticatedUser user,
                                          @Valid @RequestBody CustomerCreateRequest request) {
        return customerService.createOrLink(user.workshopId(), request);
    }

    @Operation(summary = "Corregir datos del cliente",
            description = "Solo mientras el cliente no use su cuenta; después, él mismo los mantiene.")
    @PutMapping("/{customerId}")
    public CustomerResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long customerId,
                                   @Valid @RequestBody CustomerUpdateRequest request) {
        return customerService.update(user.workshopId(), customerId, request);
    }

    @Operation(summary = "Invitar al portal de clientes",
            description = "Envía la invitación para que el cliente cree su contraseña y siga sus órdenes. "
                    + "Sirve también para reenviarla o corregir un correo mal escrito.")
    @PostMapping("/{customerId}/invitation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CustomerResponse invite(@CurrentUser AuthenticatedUser user, @PathVariable Long customerId,
                                   @Valid @RequestBody CustomerInvitationRequest request) {
        return customerService.invite(user.workshopId(), customerId, request);
    }
}
