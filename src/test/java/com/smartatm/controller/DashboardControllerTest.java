package com.smartatm.controller;

import static org.mockito.Mockito.verify;
import com.smartatm.security.RoleBasedAuthenticationSuccessHandler;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.smartatm.dto.DashboardSummaryDto;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC & Spring Security tests for {@link DashboardController}.
 */
@WebMvcTest(DashboardController.class)
@Import(SecurityConfig.class)
class DashboardControllerTest {
	@MockBean
	private RoleBasedAuthenticationSuccessHandler successHandler;
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void adminDashboard_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void adminDashboard_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void adminDashboard_asOpsAdmin_returnsDashboardWithoutSysAdminMetrics() throws Exception {
        when(dashboardService.buildDashboardSummary(false)).thenReturn(new DashboardSummaryDto());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/admin-dashboard"))
                .andExpect(model().attributeExists("summary"))
                .andExpect(model().attribute("isSysAdmin", false));

        verify(dashboardService).buildDashboardSummary(false);
    }

    @Test
    @WithMockUser(roles = "SYS_ADMIN")
    void adminDashboard_asSysAdmin_returnsDashboardWithSysAdminMetrics() throws Exception {
        when(dashboardService.buildDashboardSummary(true)).thenReturn(new DashboardSummaryDto());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/admin-dashboard"))
                .andExpect(model().attributeExists("summary"))
                .andExpect(model().attribute("isSysAdmin", true));

        verify(dashboardService).buildDashboardSummary(true);
    }
}
