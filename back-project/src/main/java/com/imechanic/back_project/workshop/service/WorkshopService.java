package com.imechanic.back_project.workshop.service;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.workshop.controller.request.WorkshopProfileRequest;
import com.imechanic.back_project.workshop.controller.request.WorkshopRegisterRequest;
import com.imechanic.back_project.workshop.controller.response.WorkshopResponse;
import com.imechanic.back_project.workshop.entity.Workshop;

public interface WorkshopService {

    /** Crea el taller y la cuenta de su administrador (pendiente de confirmar el correo). */
    RegisterResponse register(WorkshopRegisterRequest request);

    WorkshopResponse getProfile(Long workshopId);

    WorkshopResponse updateProfile(Long workshopId, WorkshopProfileRequest request);

    Workshop getEntity(Long workshopId);

    /** Siguiente correlativo de orden del taller; bloquea el taller hasta el fin de la transacción. */
    int takeNextOrderNumber(Long workshopId);
}
