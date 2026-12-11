package com.imechanic.back_project.auth.service;

/**
 * Datos de la persona detrás de una cuenta, según su rol.
 *
 * @param profileId    id de staff_member (personal) o de customer (cliente)
 * @param workshopId   taller del personal; null para clientes
 * @param workshopName nombre del taller del personal; null para clientes
 */
public record AccountProfile(Long profileId, String firstName, String lastName, Long workshopId,
                             String workshopName) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
