package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.repository.EvidenceRepository;
import com.imechanic.back_project.order.repository.OrderItemRepository;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import com.imechanic.back_project.order.service.MechanicAssignment;
import com.imechanic.back_project.workshop.service.StaffUsageChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Participación del personal en las órdenes (para decidir si se puede borrar o desactivar). */
@Component
@RequiredArgsConstructor
public class OrderStaffUsageChecker implements StaffUsageChecker {

    private final ServiceOrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final EvidenceRepository evidenceRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean hasActivity(Long staffId) {
        return orderRepository.existsByCreatedById(staffId)
                || itemRepository.existsByMechanicId(staffId)
                || evidenceRepository.existsByUploadedById(staffId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countOpenAssignments(Long staffId) {
        return itemRepository.countOpenTasks(staffId, MechanicAssignment.OPEN_TASK_STATUSES, OrderStatus.CANCELLED);
    }
}
