package com.imechanic.back_project.workshop.service;

import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.workshop.controller.request.StaffCreateRequest;
import com.imechanic.back_project.workshop.controller.request.StaffUpdateRequest;
import com.imechanic.back_project.workshop.controller.response.StaffResponse;
import com.imechanic.back_project.workshop.entity.StaffMember;

import java.util.List;

/** Personal del taller. Todas las operaciones se limitan al taller indicado (el de quien llama). */
public interface StaffService {

    /** @param role filtro opcional (null = todos) */
    List<StaffResponse> list(Long workshopId, Role role);

    StaffResponse get(Long workshopId, Long staffId);

    /** Crea la cuenta y envía la invitación para que la persona elija su contraseña. */
    StaffResponse create(Long workshopId, StaffCreateRequest request);

    StaffResponse update(Long workshopId, Long staffId, StaffUpdateRequest request);

    /** Desactiva la cuenta: no puede iniciar sesión ni recibir nuevas tareas; su historial se conserva. */
    StaffResponse disable(Long workshopId, Long staffId);

    StaffResponse enable(Long workshopId, Long staffId);

    /** Solo para quien nunca participó en una orden (p. ej. agregado por error). */
    void delete(Long workshopId, Long staffId);

    void resendInvitation(Long workshopId, Long staffId);

    /** Para otros módulos: la persona si pertenece al taller. */
    StaffMember getEntity(Long workshopId, Long staffId);
}
