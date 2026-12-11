package com.imechanic.back_project.dashboard.service.impl;

import com.imechanic.back_project.common.config.AppProperties;
import com.imechanic.back_project.customer.service.CustomerService;
import com.imechanic.back_project.dashboard.controller.response.DashboardResponse;
import com.imechanic.back_project.dashboard.service.DashboardService;
import com.imechanic.back_project.order.controller.request.OrderSearchCriteria;
import com.imechanic.back_project.order.enumeration.OrderStatus;
import com.imechanic.back_project.order.service.OrderService;
import com.imechanic.back_project.order.service.OrderStatisticsService;
import com.imechanic.back_project.order.service.OrderStatisticsService.DeliveredTotals;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final int RECENT_ORDERS = 5;

    private final OrderStatisticsService statistics;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final AppProperties appProperties;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse get(Long workshopId) {
        ZoneId zone = appProperties.timeZone();
        LocalDate today = LocalDate.now(clock.withZone(zone));
        Instant startOfToday = today.atStartOfDay(zone).toInstant();
        Instant startOfTomorrow = today.plusDays(1).atStartOfDay(zone).toInstant();
        Instant startOfMonth = today.withDayOfMonth(1).atStartOfDay(zone).toInstant();

        Map<OrderStatus, Long> byStatus = statistics.countByStatus(workshopId);
        DeliveredTotals todayTotals = statistics.delivered(workshopId, startOfToday, startOfTomorrow);
        DeliveredTotals monthTotals = statistics.delivered(workshopId, startOfMonth, startOfTomorrow);

        return new DashboardResponse(
                byStatus.get(OrderStatus.OPEN), byStatus.get(OrderStatus.IN_PROGRESS), byStatus.get(OrderStatus.READY),
                statistics.countVehiclesInWorkshop(workshopId),
                todayTotals.orders(), todayTotals.revenue(), monthTotals.orders(), monthTotals.revenue(),
                customerService.countForWorkshop(workshopId),
                orderService.mechanicOptions(workshopId, null).stream()
                        .sorted(Comparator.comparingLong(m -> -m.openTasks()))
                        .toList(),
                orderService.search(workshopId, new OrderSearchCriteria(null, null, null, null, null, null), 0,
                        RECENT_ORDERS).content());
    }
}
