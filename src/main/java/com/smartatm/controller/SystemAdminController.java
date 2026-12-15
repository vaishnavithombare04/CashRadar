package com.smartatm.controller;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Spring MVC controller for System Administrator oversight screens.
 * Protected under /sysadmin/** by SecurityConfig (ROLE_SYS_ADMIN only).
 */
@Controller
@RequestMapping("/sysadmin")
public class SystemAdminController {

    private final AuditService auditService;

    public SystemAdminController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/audit-logs")
    public String viewAuditLogs(
            @ModelAttribute("filter") AuditFilterCriteriaDto filter,
            Model model) {

        Page<AuditLogViewDto> auditPage;
        try {
            auditPage = auditService.searchAuditLogs(filter);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            auditPage = Page.empty();
        }

        model.addAttribute("auditPage", auditPage);
        model.addAttribute("entityTypes", auditService.getDistinctEntityTypes());
        model.addAttribute("actions", auditService.getDistinctActions());
        model.addAttribute("actors", auditService.getAllActors());
        return "admin/audit-log";
    }
}
