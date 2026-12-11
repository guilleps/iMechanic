package com.imechanic.back_project.customer.controller.response;

/**
 * @param existing el cliente ya existía en la plataforma y solo se vinculó al taller (sus datos no cambiaron)
 */
public record CustomerCreatedResponse(CustomerResponse customer, boolean existing) {
}
