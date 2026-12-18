package com.smartatm.controller;

import static org.mockito.Mockito.when;
import com.smartatm.security.RoleBasedAuthenticationSuccessHandler;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.smartatm.dto.AtmReportSummaryDto;
import com.smartatm.dto.CashReportSummaryDto;
import com.smartatm.dto.IssueReportSummaryDto;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC and security tests for {@link ReportController}.
 */
@WebMvcTest(ReportController.class)
@Import(SecurityConfig.class)
class ReportControllerTest {
	@MockBean
	private RoleBasedAuthenticationSuccessHandler successHandler;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void atmReports_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/reports/atms"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void atmReports_asOpsAdmin_returnsAtmReportView() throws Exception {
        when(reportService.generateAtmReport()).thenReturn(new AtmReportSummaryDto());

        mockMvc.perform(get("/admin/reports/atms"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/atm-report"))
                .andExpect(model().attributeExists("atmReport"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void cashReports_asOpsAdmin_returnsCashReportView() throws Exception {
        when(reportService.generateCashReport()).thenReturn(new CashReportSummaryDto());

        mockMvc.perform(get("/admin/reports/cash"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/cash-report"))
                .andExpect(model().attributeExists("cashReport"));
    }

    @Test
    @WithMockUser(roles = "SYS_ADMIN")
    void issueReports_asSysAdmin_returnsIssueReportView() throws Exception {
        when(reportService.generateIssueAndAuditReport()).thenReturn(new IssueReportSummaryDto());

        mockMvc.perform(get("/admin/reports/issues"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/issue-report"))
                .andExpect(model().attributeExists("issueReport"));
    }
}
