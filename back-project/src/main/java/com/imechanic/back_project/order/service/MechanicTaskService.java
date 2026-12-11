package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.order.controller.response.MechanicProfileResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskSummaryResponse;

import java.util.List;

/** Trabajo del mecánico: solo ve y modifica los servicios que tiene asignados. */
public interface MechanicTaskService {

    /** Pendientes y en progreso. */
    List<MechanicTaskSummaryResponse> openTasks(AuthenticatedUser mechanic);

    /** Terminadas, de la más reciente a la más antigua. */
    PageResponse<MechanicTaskSummaryResponse> completedTasks(AuthenticatedUser mechanic, int page, int size);

    MechanicTaskResponse get(AuthenticatedUser mechanic, Long taskId);

    MechanicTaskResponse start(AuthenticatedUser mechanic, Long taskId);

    MechanicTaskResponse setStepCompleted(AuthenticatedUser mechanic, Long taskId, Long stepId, boolean completed);

    /** Exige el checklist completo. Si era el último servicio, la orden queda lista y se avisa al cliente. */
    MechanicTaskResponse complete(AuthenticatedUser mechanic, Long taskId);

    MechanicProfileResponse profile(AuthenticatedUser mechanic);
}
