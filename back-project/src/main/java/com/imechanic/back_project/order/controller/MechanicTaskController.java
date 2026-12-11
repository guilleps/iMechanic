package com.imechanic.back_project.order.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.request.StepUpdateRequest;
import com.imechanic.back_project.order.controller.response.EvidenceResponse;
import com.imechanic.back_project.order.controller.response.MechanicProfileResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskSummaryResponse;
import com.imechanic.back_project.order.service.EvidenceService;
import com.imechanic.back_project.order.service.MechanicTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/mechanic")
@RequiredArgsConstructor
@Tag(name = "Mis tareas (mecánico)", description = "Servicios asignados: iniciar, marcar el checklist, fotos y terminar")
public class MechanicTaskController {

    private final MechanicTaskService taskService;
    private final EvidenceService evidenceService;

    @Operation(summary = "Mis datos, especialidades y número de tareas")
    @GetMapping("/profile")
    public MechanicProfileResponse profile(@CurrentUser AuthenticatedUser user) {
        return taskService.profile(user);
    }

    @Operation(summary = "Tareas abiertas", description = "Primero las que están en progreso; luego las pendientes, "
            + "de la más antigua a la más reciente.")
    @GetMapping("/tasks")
    public List<MechanicTaskSummaryResponse> openTasks(@CurrentUser AuthenticatedUser user) {
        return taskService.openTasks(user);
    }

    @Operation(summary = "Tareas terminadas")
    @GetMapping("/tasks/completed")
    public PageResponse<MechanicTaskSummaryResponse> completedTasks(@CurrentUser AuthenticatedUser user,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "20") int size) {
        return taskService.completedTasks(user, page, size);
    }

    @Operation(summary = "Ver una tarea", description = "Con el vehículo, el motivo de la visita, el checklist y "
            + "las fotos.")
    @GetMapping("/tasks/{taskId}")
    public MechanicTaskResponse get(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId) {
        return taskService.get(user, taskId);
    }

    @Operation(summary = "Iniciar una tarea")
    @PostMapping("/tasks/{taskId}/start")
    public MechanicTaskResponse start(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId) {
        return taskService.start(user, taskId);
    }

    @Operation(summary = "Marcar o desmarcar un paso del checklist", description = "Con la tarea en progreso.")
    @PatchMapping("/tasks/{taskId}/steps/{stepId}")
    public MechanicTaskResponse setStep(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId,
                                        @PathVariable Long stepId, @Valid @RequestBody StepUpdateRequest request) {
        return taskService.setStepCompleted(user, taskId, stepId, request.completed());
    }

    @Operation(summary = "Terminar una tarea",
            description = "Exige el checklist completo. Si era la última de la orden, la orden queda lista y se "
                    + "avisa al cliente por correo.")
    @PostMapping("/tasks/{taskId}/complete")
    public MechanicTaskResponse complete(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId) {
        return taskService.complete(user, taskId);
    }

    @Operation(summary = "Subir una foto de la tarea", description = "JPEG, PNG o WEBP; con la tarea ya iniciada.")
    @PostMapping(value = "/tasks/{taskId}/evidences", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EvidenceResponse addEvidence(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId,
                                        @RequestPart("file") MultipartFile file,
                                        @RequestParam(required = false) String description) {
        return evidenceService.addToTask(user, taskId, file, description);
    }

    @Operation(summary = "Borrar una foto que subí")
    @DeleteMapping("/tasks/{taskId}/evidences/{evidenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvidence(@CurrentUser AuthenticatedUser user, @PathVariable Long taskId,
                               @PathVariable Long evidenceId) {
        evidenceService.deleteFromTask(user, taskId, evidenceId);
    }
}
