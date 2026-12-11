package com.imechanic.back_project.catalog.service;

import com.imechanic.back_project.catalog.controller.response.ServiceSummaryResponse;
import com.imechanic.back_project.workshop.entity.StaffMember;

import java.util.List;
import java.util.Set;

/** Qué servicios sabe realizar cada mecánico. */
public interface SpecialtyService {

    List<ServiceSummaryResponse> list(Long workshopId, Long mechanicId);

    /** Reemplaza todas las especialidades del mecánico. */
    List<ServiceSummaryResponse> replace(Long workshopId, Long mechanicId, Set<Long> serviceIds);

    boolean isQualified(Long mechanicId, Long serviceId);

    /** Mecánicos activos del taller que saben realizar el servicio. */
    List<StaffMember> findQualifiedMechanics(Long workshopId, Long serviceId);
}
