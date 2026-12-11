package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import com.imechanic.back_project.order.repository.projection.OrderStatusCount;
import com.imechanic.back_project.order.service.OrderStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderStatisticsServiceImpl implements OrderStatisticsService {

    private final ServiceOrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<OrderStatus, Long> countByStatus(Long workshopId) {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, 0L);
        }
        for (OrderStatusCount count : orderRepository.countByStatus(workshopId)) {
            counts.put(count.getStatus(), count.getTotal());
        }
        return counts;
    }

    @Override
    @Transactional(readOnly = true)
    public long countVehiclesInWorkshop(Long workshopId) {
        return orderRepository.countVehiclesIn(workshopId, OrderServiceImpl.ACTIVE_STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveredTotals delivered(Long workshopId, Instant from, Instant to) {
        return new DeliveredTotals(
                orderRepository.countDelivered(workshopId, OrderStatus.DELIVERED, from, to),
                orderRepository.sumDelivered(workshopId, OrderStatus.DELIVERED, from, to));
    }
}
