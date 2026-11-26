package com.exam.examserver.service;

import com.exam.examserver.helper.DashboardStats;

import java.security.Principal;

public interface DashboardService {
    DashboardStats getStats(Principal principal);
}
