package com.smartatm.controller;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.dto.UserRoleUpdateDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.security.CustomUserDetails;
import com.smartatm.service.AuditService;
import com.smartatm.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller for System Administrator oversight screens:
 * audit logs (/sysadmin/audit-logs) and user/role management (/sysadmin/users).
 * Protected under /sysadmin/** by SecurityConfig (ROLE_SYS_ADMIN only).
 */
@Controller
@RequestMapping("/sysadmin")
public class SystemAdminController {

    private final AuditService auditService;
    private final UserManagementService userManagementService;

    public SystemAdminController(AuditService auditService, UserManagementService userManagementService) {
        this.auditService = auditService;
        this.userManagementService = userManagementService;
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

    @GetMapping("/users")
    public String listUsers(Authentication authentication, Model model) {
        model.addAttribute("users", userManagementService.getAllUsers());
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentAdminId", resolveCurrentAdminId(authentication));
        return "admin/user-management";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("roleUpdate") UserRoleUpdateDto roleUpdate,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid role.");
            return "redirect:/sysadmin/users";
        }

        try {
            Long currentAdminId = resolveCurrentAdminId(authentication);
            User updated = userManagementService.updateUserRole(id, roleUpdate.getRole(), currentAdminId);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Role for '" + updated.getEmail() + "' updated to " + updated.getRole().getDisplayName() + "."
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/sysadmin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            Long currentAdminId = resolveCurrentAdminId(authentication);
            User updated = userManagementService.toggleUserActive(id, currentAdminId);
            String statusLabel = updated.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Account '" + updated.getEmail() + "' has been " + statusLabel + "."
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/sysadmin/users";
    }

    private Long resolveCurrentAdminId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUserId();
        }
        return userManagementService.findUserIdByEmail(authentication.getName());
    }
}
