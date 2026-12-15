package com.smartatm.controller;

import com.smartatm.dto.DashboardSummaryDto;
import com.smartatm.enums.Role;
import com.smartatm.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Serves the Operations & System Administrator dashboard under /admin/dashboard
 * (protected for ROLE_OPS_ADMIN and ROLE_SYS_ADMIN by SecurityConfig).
 */
@Controller
@RequestMapping("/admin")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Authentication authentication, Model model) {
        boolean isSysAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(a -> Role.ROLE_SYS_ADMIN.name().equals(a.getAuthority()));

        DashboardSummaryDto summary = dashboardService.buildDashboardSummary(isSysAdmin);
        model.addAttribute("summary", summary);
        model.addAttribute("isSysAdmin", isSysAdmin);
        return "admin/admin-dashboard";
    }
}
