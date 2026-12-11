package com.imechanic.back_project.order.service;

import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.repository.OrderItemRepository;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga una orden bloqueándola hasta el fin de la transacción. Toda modificación de una orden (o de sus
 * servicios) pasa por aquí, así los cambios simultáneos se aplican uno tras otro sobre datos frescos.
 */
@Component
@RequiredArgsConstructor
public class OrderLocks {

    private final ServiceOrderRepository orderRepository;
    private final OrderItemRepository itemRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public ServiceOrder lockOrder(Long workshopId, Long orderId) {
        return orderRepository.findForUpdate(orderId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
    }

    /** La orden de una tarea asignada al mecánico. */
    @Transactional(propagation = Propagation.MANDATORY)
    public ServiceOrder lockOrderOfTask(Long workshopId, Long mechanicId, Long taskId) {
        Long orderId = itemRepository.findOrderIdOfTask(taskId, mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        return lockOrder(workshopId, orderId);
    }
}
