package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.common.web.Pagination;
import com.imechanic.back_project.order.controller.response.OrderDetailResponse;
import com.imechanic.back_project.order.controller.response.OrderEventResponse;
import com.imechanic.back_project.order.controller.response.OrderSummaryResponse;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.mapper.OrderMapper;
import com.imechanic.back_project.order.repository.EvidenceRepository;
import com.imechanic.back_project.order.repository.OrderEventRepository;
import com.imechanic.back_project.order.repository.ServiceOrderRepository;
import com.imechanic.back_project.order.service.CustomerOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerOrderServiceImpl implements CustomerOrderService {

    private final ServiceOrderRepository orderRepository;
    private final EvidenceRepository evidenceRepository;
    private final OrderEventRepository eventRepository;
    private final OrderMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> list(Long customerId, OrderStatus status, int page, int size) {
        return PageResponse.of(orderRepository.findForCustomer(customerId, status,
                Pagination.of(page, size, Sort.unsorted())), mapper::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse get(Long customerId, Long orderId) {
        ServiceOrder order = find(customerId, orderId);
        return mapper.toDetail(order, evidenceRepository.findAllByOrder(order.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEventResponse> timeline(Long customerId, Long orderId) {
        ServiceOrder order = find(customerId, orderId);
        return eventRepository.findAllByOrderIdOrderByCreatedAtAscIdAsc(order.getId()).stream()
                .map(mapper::toEvent)
                .toList();
    }

    private ServiceOrder find(Long customerId, Long orderId) {
        return orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
    }
}
