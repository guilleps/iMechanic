package com.imechanic.back_project.order.repository.projection;

import com.imechanic.back_project.order.enumeration.ItemStatus;

public interface ItemStatusCount {

    ItemStatus getStatus();

    long getTotal();
}
