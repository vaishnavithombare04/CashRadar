package com.smartatm.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.dto.UserSummaryDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.AuditService;
import com.smartatm.service.UserManagementService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC & Spring Security tests for SystemAdminController audit log and user management routes.
 */
@WebMvcTest(SystemAdminController.class)
@Import(SecurityConfig.class)
class SystemAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditService auditService;

    @MockBean
    private UserManagementService userManagementService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void auditLogs_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/sysadmin/audit-logs"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void auditLogs_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/sysadmin/audit-logs"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void auditLogs_asOpsAdmin_isForbidden() throws Exception {
        mockMvc.perform(get("/sysadmin/audit-logs"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "SYS_ADMIN")
    void auditLogs_asSysAdminWithFilters_returnsAuditLogView() throws Exception {
        AuditLogViewDto row = new AuditLogViewDto();
        row.setAuditId(1L);
        row.setAction("DEACTIVATE_ATM");
        row.setEntityType("ATM");
        row.setEntityId(5L);
        row.setActorName("Sys Admin");
        row.setDetails("Deactivated ATM ATM-DEL-001");
        row.setFormattedCreatedAt("15 Dec 2026, 02:10:00 AM");

        when(auditService.searchAuditLogs(any(AuditFilterCriteriaDto.class)))
                .thenReturn(new PageImpl<>(List.of(row), PageRequest.of(0, 15), 1));
        when(auditService.getDistinctEntityTypes()).thenReturn(List.of("ATM"));
        when(auditService.getDistinctActions()).thenReturn(List.of("DEACTIVATE_ATM"));
        when(auditService.getAllActors()).thenReturn(List.of());

        mockMvc.perform(get("/sysadmin/audit-logs")
                        .param("entityType", "ATM")
                        .param("action", "DEACTIVATE_ATM")
                        .param("actorKeyword", "admin")
                        .param("fromDate", "2026-12-01")
                        .param("toDate", "2026-12-15")
                        .param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/audit-log"))
                .andExpect(model().attributeExists("auditPage", "entityTypes", "actions", "actors"));

        ArgumentCaptor<AuditFilterCriteriaDto> captor = ArgumentCaptor.forClass(AuditFilterCriteriaDto.class);
        verify(auditService).searchAuditLogs(captor.capture());
        AuditFilterCriteriaDto captured = captor.getValue();
        org.junit.jupiter.api.Assertions.assertEquals("ATM", captured.getEntityType());
        org.junit.jupiter.api.Assertions.assertEquals("DEACTIVATE_ATM", captured.getAction());
        org.junit.jupiter.api.Assertions.assertEquals("admin", captured.getActorKeyword());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 12, 1), captured.getFromDate());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 12, 15), captured.getToDate());
    }

    @Test
    @WithMockUser(roles = "SYS_ADMIN")
    void auditLogs_invalidDateRange_displaysErrorMessage() throws Exception {
        when(auditService.searchAuditLogs(any(AuditFilterCriteriaDto.class)))
                .thenThrow(new IllegalArgumentException("From date cannot be after To date."));
        when(auditService.getDistinctEntityTypes()).thenReturn(List.of());
        when(auditService.getDistinctActions()).thenReturn(List.of());
        when(auditService.getAllActors()).thenReturn(List.of());

        mockMvc.perform(get("/sysadmin/audit-logs")
                        .param("fromDate", "2026-12-20")
                        .param("toDate", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/audit-log"))
                .andExpect(model().attribute("errorMessage", "From date cannot be after To date."));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void usersPage_asOpsAdmin_isForbidden() throws Exception {
        mockMvc.perform(get("/sysadmin/users"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "sysadmin@cashradar.in", roles = "SYS_ADMIN")
    void usersPage_asSysAdmin_returnsUserManagementView() throws Exception {
        UserSummaryDto userDto = new UserSummaryDto();
        userDto.setUserId(1L);
        userDto.setFullName("Sys Admin");
        userDto.setEmail("sysadmin@cashradar.in");
        userDto.setRole(Role.ROLE_SYS_ADMIN);
        userDto.setActive(true);

        when(userManagementService.getAllUsers()).thenReturn(List.of(userDto));
        when(userManagementService.findUserIdByEmail("sysadmin@cashradar.in")).thenReturn(1L);

        mockMvc.perform(get("/sysadmin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-management"))
                .andExpect(model().attributeExists("users", "roles", "currentAdminId"));
    }

    @Test
    @WithMockUser(username = "sysadmin@cashradar.in", roles = "SYS_ADMIN")
    void updateUserRole_validWithCsrf_redirectsWithSuccessFlash() throws Exception {
        User updated = new User();
        updated.setUserId(5L);
        updated.setEmail("customer@cashradar.in");
        updated.setRole(Role.ROLE_OPS_ADMIN);

        when(userManagementService.findUserIdByEmail("sysadmin@cashradar.in")).thenReturn(1L);
        when(userManagementService.updateUserRole(5L, Role.ROLE_OPS_ADMIN, 1L)).thenReturn(updated);

        mockMvc.perform(post("/sysadmin/users/5/role")
                        .with(csrf())
                        .param("role", "ROLE_OPS_ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sysadmin/users"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "sysadmin@cashradar.in", roles = "SYS_ADMIN")
    void updateUserRole_missingCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/sysadmin/users/5/role")
                        .param("role", "ROLE_OPS_ADMIN"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "sysadmin@cashradar.in", roles = "SYS_ADMIN")
    void updateUserRole_invalidRoleParam_redirectsWithErrorFlash() throws Exception {
        mockMvc.perform(post("/sysadmin/users/5/role")
                        .with(csrf())
                        .param("role", "INVALID_ROLE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sysadmin/users"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @WithMockUser(username = "sysadmin@cashradar.in", roles = "SYS_ADMIN")
    void updateUserRole_selfDemotionRejected_redirectsWithErrorFlash() throws Exception {
        when(userManagementService.findUserIdByEmail("sysadmin@cashradar.in")).thenReturn(1L);
        when(userManagementService.updateUserRole(1L, Role.ROLE_CUSTOMER, 1L))
                .thenThrow(new IllegalStateException("Administrators cannot demote their own role."));

        mockMvc.perform(post("/sysadmin/users/1/role")
                        .with(csrf())
                        .param("role", "ROLE_CUSTOMER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sysadmin/users"))
                .andExpect(flash().attribute("errorMessage", "Administrators cannot demote their own role."));
    }
}
