package com.imechanic.back_project.workshop.controller;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.workshop.controller.request.WorkshopRegisterRequest;
import com.imechanic.back_project.workshop.service.WorkshopService;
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
@Tag(name = "Registro", description = "Alta pública de talleres y clientes")
public class WorkshopRegistrationController {

    private final WorkshopService workshopService;

    @Operation(summary = "Registrar un taller",
            description = "Crea el taller y la cuenta de su administrador. Llega un correo para confirmar la "
                    + "cuenta; hasta entonces no se puede iniciar sesión.")
    @ApiResponse(responseCode = "201", description = "Taller registrado; falta confirmar el correo")
    @ApiResponse(responseCode = "409", description = "El correo ya tiene una cuenta")
    @SecurityRequirements
    @PostMapping("/api/auth/register/workshop")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody WorkshopRegisterRequest request) {
        return workshopService.register(request);
    }
}
