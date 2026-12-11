package com.imechanic.back_project.customer.service;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.customer.controller.request.CustomerCreateRequest;
import com.imechanic.back_project.customer.controller.request.CustomerInvitationRequest;
import com.imechanic.back_project.customer.controller.request.CustomerRegisterRequest;
import com.imechanic.back_project.customer.controller.request.CustomerUpdateRequest;
import com.imechanic.back_project.customer.controller.response.CustomerCreatedResponse;
import com.imechanic.back_project.customer.controller.response.CustomerResponse;
import com.imechanic.back_project.customer.entity.Customer;

public interface CustomerService {

    // ---- Registro y perfil propio ----

    RegisterResponse register(CustomerRegisterRequest request);

    CustomerResponse getProfile(Long customerId);

    CustomerResponse updateProfile(Long customerId, CustomerUpdateRequest request);

    // ---- Clientes del taller ----

    PageResponse<CustomerResponse> search(Long workshopId, String query, int page, int size);

    CustomerResponse get(Long workshopId, Long customerId);

    /** Registra al cliente, o vincula al taller el que ya existe con ese correo o documento. */
    CustomerCreatedResponse createOrLink(Long workshopId, CustomerCreateRequest request);

    /** Solo mientras el cliente no use su propia cuenta. */
    CustomerResponse update(Long workshopId, Long customerId, CustomerUpdateRequest request);

    /** Envía (o corrige y reenvía) la invitación al portal del cliente. */
    CustomerResponse invite(Long workshopId, Long customerId, CustomerInvitationRequest request);

    // ---- Para otros módulos ----

    /** El cliente si es del taller. */
    Customer getForWorkshop(Long workshopId, Long customerId);

    Customer getEntity(Long customerId);

    boolean isLinked(Long workshopId, Long customerId);

    long countForWorkshop(Long workshopId);

    /** Vincula el cliente al taller si aún no lo está (p. ej. al atender un vehículo suyo). */
    void link(Long workshopId, Customer customer);
}
