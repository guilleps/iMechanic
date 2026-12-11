package com.imechanic.back_project.order.event;

/**
 * Una orden quedó lista: se avisa al cliente por correo. Lleva todos los datos del correo para que el
 * listener no consulte la base de datos fuera de la transacción.
 *
 * @param portalLink enlace a la orden en el portal; null si el cliente aún no activa su cuenta
 */
public record OrderReadyEvent(String email, String customerName, String orderCode, String plate,
                              String vehicleName, String workshopName, String workshopAddress,
                              String workshopPhone, String portalLink) {
}
