package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.DashboardDto;

public interface DashboardService {
    DashboardDto getDashboardData(int month,int year);
}
