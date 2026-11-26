package com.exam.examserver.controller;

import com.exam.examserver.helper.DashboardStats;
import com.exam.examserver.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /** Requires a valid Bearer token; the payload is scoped to the caller's role. */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats(Principal principal) {
        return ResponseEntity.ok(dashboardService.getStats(principal));
    }
}
