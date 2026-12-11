package com.imechanic.back_project.dashboard.service;

import com.imechanic.back_project.dashboard.controller.response.DashboardResponse;

public interface DashboardService {

    DashboardResponse get(Long workshopId);
}
