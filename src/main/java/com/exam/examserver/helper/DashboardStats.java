package com.exam.examserver.helper;

import lombok.Data;

import java.util.Date;
import java.util.Map;

/** Role-aware payload consumed by both dashboards. */
@Data
public class DashboardStats {
    private String role;
    private String username;
    private Map<String, Object> totals;
    private Map<String, Object> mine;
    private Date generatedAt;
}
