package com.imechanic.back_project.order.repository.projection;

import com.imechanic.back_project.order.enumeration.OrderStatus;

public interface OrderStatusCount {

    OrderStatus getStatus();

    long getTotal();
}
