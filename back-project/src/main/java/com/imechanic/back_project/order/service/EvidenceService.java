package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.order.controller.response.EvidenceResponse;
import org.springframework.web.multipart.MultipartFile;

/** Fotos de evidencia (JPEG, PNG o WEBP, reconocidas por su contenido). */
public interface EvidenceService {

    /** Foto de recepción o entrega, subida por el personal de atención. */
    EvidenceResponse addToOrder(AuthenticatedUser staff, Long orderId, MultipartFile file, String description);

    void deleteFromOrder(AuthenticatedUser staff, Long orderId, Long evidenceId);

    /** Foto del mecánico durante su tarea (una vez iniciada). */
    EvidenceResponse addToTask(AuthenticatedUser mechanic, Long taskId, MultipartFile file, String description);

    /** El mecánico solo borra las fotos que él subió a su tarea. */
    void deleteFromTask(AuthenticatedUser mechanic, Long taskId, Long evidenceId);
}
