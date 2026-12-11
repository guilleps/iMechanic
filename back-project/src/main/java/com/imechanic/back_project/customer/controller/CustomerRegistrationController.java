package com.imechanic.back_project.customer.controller;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.customer.controller.request.CustomerRegisterRequest;
import com.imechanic.back_project.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Registro")
public class CustomerRegistrationController {

    private final CustomerService customerService;

    @Operation(summary = "Registrarse como cliente",
            description = "Llega un correo para confirmar la cuenta. Si un taller ya te registró con ese correo, "
                    + "se usa esa misma cuenta y verás tus vehículos y órdenes.")
    @ApiResponse(responseCode = "201", description = "Registro recibido; falta confirmar el correo")
    @ApiResponse(responseCode = "409", description = "El correo o el documento ya están registrados")
    @SecurityRequirements
    @PostMapping("/api/auth/register/customer")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody CustomerRegisterRequest request) {
        return customerService.register(request);
    }
}
