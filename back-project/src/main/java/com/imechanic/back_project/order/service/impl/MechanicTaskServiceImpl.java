package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.catalog.service.SpecialtyService;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.common.web.Pagination;
import com.imechanic.back_project.order.controller.response.MechanicProfileResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskResponse;
import com.imechanic.back_project.order.controller.response.MechanicTaskSummaryResponse;
import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderEventType;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.mapper.OrderMapper;
import com.imechanic.back_project.order.repository.EvidenceRepository;
import com.imechanic.back_project.order.repository.OrderItemRepository;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import com.imechanic.back_project.order.repository.projection.ItemStatusCount;
import com.imechanic.back_project.order.service.MechanicAssignment;
import com.imechanic.back_project.order.service.MechanicTaskService;
import com.imechanic.back_project.order.service.OrderLocks;
import com.imechanic.back_project.order.service.OrderTimeline;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MechanicTaskServiceImpl implements MechanicTaskService {

    private final OrderItemRepository itemRepository;
    private final ServiceOrderRepository orderRepository;
    private final EvidenceRepository evidenceRepository;
    private final StaffService staffService;
    private final SpecialtyService specialtyService;
    private final OrderLocks locks;
    private final OrderTimeline orderTimeline;
    private final OrderMapper mapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<MechanicTaskSummaryResponse> openTasks(AuthenticatedUser mechanic) {
        return itemRepository.findOpenTasks(mechanic.staffId(), MechanicAssignment.OPEN_TASK_STATUSES,
                        ItemStatus.IN_PROGRESS, OrderStatus.CANCELLED).stream()
                .map(mapper::toTaskSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MechanicTaskSummaryResponse> completedTasks(AuthenticatedUser mechanic, int page, int size) {
        return PageResponse.of(itemRepository.findTasksByStatus(mechanic.staffId(), ItemStatus.COMPLETED,
                Pagination.of(page, size, Sort.unsorted())), mapper::toTaskSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public MechanicTaskResponse get(AuthenticatedUser mechanic, Long taskId) {
        Long orderId = itemRepository.findOrderIdOfTask(taskId, mechanic.staffId())
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        ServiceOrder order = orderRepository.findByIdAndWorkshopId(orderId, mechanic.workshopId())
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        return task(order.getItem(taskId));
    }

    @Override
    @Transactional
    public MechanicTaskResponse start(AuthenticatedUser mechanic, Long taskId) {
        ServiceOrder order = locks.lockOrderOfTask(mechanic.workshopId(), mechanic.staffId(), taskId);
        OrderItem item = order.getItem(taskId);
        order.startItem(item, clock.instant());
        orderTimeline.record(order, item, OrderEventType.ITEM_STARTED, "Inició: " + item.getServiceName(),
                item.getMechanic().getFullName());
        return task(item);
    }

    @Override
    @Transactional
    public MechanicTaskResponse setStepCompleted(AuthenticatedUser mechanic, Long taskId, Long stepId,
                                                 boolean completed) {
        ServiceOrder order = locks.lockOrderOfTask(mechanic.workshopId(), mechanic.staffId(), taskId);
        OrderItem item = order.getItem(taskId);
        order.setStepCompleted(item, stepId, completed, clock.instant());
        return task(item);
    }

    @Override
    @Transactional
    public MechanicTaskResponse complete(AuthenticatedUser mechanic, Long taskId) {
        ServiceOrder order = locks.lockOrderOfTask(mechanic.workshopId(), mechanic.staffId(), taskId);
        OrderItem item = order.getItem(taskId);
        Instant now = clock.instant();
        boolean becameReady = order.completeItem(item, now);
        String actorName = item.getMechanic().getFullName();
        orderTimeline.record(order, item, OrderEventType.ITEM_COMPLETED, "Terminó: " + item.getServiceName(),
                actorName);
        if (becameReady) {
            orderTimeline.ready(order, actorName);
        }
        return task(item);
    }

    @Override
    @Transactional(readOnly = true)
    public MechanicProfileResponse profile(AuthenticatedUser mechanic) {
        StaffMember member = staffService.getEntity(mechanic.workshopId(), mechanic.staffId());
        Map<ItemStatus, Long> counts = itemRepository
                .countByStatusForMechanic(member.getId(), OrderStatus.CANCELLED).stream()
                .collect(Collectors.toMap(ItemStatusCount::getStatus, ItemStatusCount::getTotal));
        return new MechanicProfileResponse(member.getId(), member.getFirstName(), member.getLastName(),
                member.getUser().getEmail(), member.getPhone(), member.getWorkshop().getName(),
                specialtyService.list(mechanic.workshopId(), member.getId()),
                counts.getOrDefault(ItemStatus.PENDING, 0L), counts.getOrDefault(ItemStatus.IN_PROGRESS, 0L),
                counts.getOrDefault(ItemStatus.COMPLETED, 0L));
    }

    private MechanicTaskResponse task(OrderItem item) {
        return mapper.toTask(item, evidenceRepository.findAllByOrder(item.getOrder().getId()));
    }
}
