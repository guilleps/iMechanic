package com.imechanic.back_project.workshop.controller;

import com.imechanic.back_project.common.security.Authorities;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.web.MessageResponse;
import com.imechanic.back_project.workshop.controller.request.StaffCreateRequest;
import com.imechanic.back_project.workshop.controller.request.StaffUpdateRequest;
import com.imechanic.back_project.workshop.controller.response.StaffResponse;
import com.imechanic.back_project.workshop.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshop/staff")
@RequiredArgsConstructor
@PreAuthorize(Authorities.ADMIN)
@Tag(name = "Personal", description = "Administración del personal del taller (solo el administrador)")
public class StaffController {

    private final StaffService staffService;

    @Operation(summary = "Listar el personal", description = "Filtra por rol si se indica.")
    @GetMapping
    public List<StaffResponse> list(@CurrentUser AuthenticatedUser user,
                                    @RequestParam(required = false) Role role) {
        return staffService.list(user.workshopId(), role);
    }

    @Operation(summary = "Ver a una persona del personal")
    @GetMapping("/{staffId}")
    public StaffResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId) {
        return staffService.get(user.workshopId(), staffId);
    }

    @Operation(summary = "Agregar personal",
            description = "Crea la cuenta de un mecánico o de atención y le envía una invitación para "
                    + "que elija su contraseña.")
    @ApiResponse(responseCode = "201", description = "Invitación enviada")
    @ApiResponse(responseCode = "409", description = "El correo ya tiene una cuenta")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse create(@CurrentUser AuthenticatedUser user,
                                @Valid @RequestBody StaffCreateRequest request) {
        return staffService.create(user.workshopId(), request);
    }

    @Operation(summary = "Actualizar datos personales")
    @PutMapping("/{staffId}")
    public StaffResponse update(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId,
                                @Valid @RequestBody StaffUpdateRequest request) {
        return staffService.update(user.workshopId(), staffId, request);
    }

    @Operation(summary = "Desactivar",
            description = "Cierra sus sesiones y le impide entrar. Su historial se conserva. Un mecánico con "
                    + "tareas sin terminar debe reasignarlas antes.")
    @PostMapping("/{staffId}/disable")
    public StaffResponse disable(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId) {
        return staffService.disable(user.workshopId(), staffId);
    }

    @Operation(summary = "Reactivar")
    @PostMapping("/{staffId}/enable")
    public StaffResponse enable(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId) {
        return staffService.enable(user.workshopId(), staffId);
    }

    @Operation(summary = "Eliminar",
            description = "Solo si nunca participó en una orden (por ejemplo, si se agregó por error).")
    @DeleteMapping("/{staffId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId) {
        staffService.delete(user.workshopId(), staffId);
    }

    @Operation(summary = "Reenviar la invitación", description = "Si aún no creó su contraseña.")
    @PostMapping("/{staffId}/invitation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse resendInvitation(@CurrentUser AuthenticatedUser user, @PathVariable Long staffId) {
        staffService.resendInvitation(user.workshopId(), staffId);
        return new MessageResponse("Invitación reenviada.");
    }
}
