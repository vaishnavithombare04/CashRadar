package com.smartatm.controller;

import com.smartatm.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Serves administrative analytical reports under /admin/reports/**
 * (protected for ROLE_OPS_ADMIN and ROLE_SYS_ADMIN by SecurityConfig).
 */
@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/atms")
    public String atmReports(Model model) {
        model.addAttribute("atmReport", reportService.generateAtmReport());
        return "reports/atm-report";
    }

    @GetMapping("/cash")
    public String cashReports(Model model) {
        model.addAttribute("cashReport", reportService.generateCashReport());
        return "reports/cash-report";
    }

    @GetMapping("/issues")
    public String issueReports(Model model) {
        model.addAttribute("issueReport", reportService.generateIssueAndAuditReport());
        return "reports/issue-report";
    }
}
