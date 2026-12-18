package com.smartatm.controller;

import static org.mockito.ArgumentMatchers.any;
import com.smartatm.security.RoleBasedAuthenticationSuccessHandler;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.smartatm.dto.IssueViewDto;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import com.smartatm.exception.UnauthorizedIssueAccessException;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.IssueService;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC and Spring Security tests for {@link IssueController}.
 */
@WebMvcTest(IssueController.class)
@Import(SecurityConfig.class)
class IssueControllerTest {
	@MockBean
	private RoleBasedAuthenticationSuccessHandler successHandler;
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IssueService issueService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void myIssues_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/issues/my"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "ops@example.com", roles = "OPS_ADMIN")
    void reportIssue_asOpsAdmin_isForbidden() throws Exception {
        mockMvc.perform(get("/issues/report"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "cust@example.com", roles = "CUSTOMER")
    void adminIssueQueue_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/issues"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "cust@example.com", roles = "CUSTOMER")
    void submitIssue_validWithCsrf_redirectsToMyIssues() throws Exception {
        IssueViewDto created = new IssueViewDto();
        created.setIssueId(1L);
        created.setReferenceNumber("ISS-20261216-0001");
        created.setStatus(IssueStatus.OPEN);

        when(issueService.submitIssue(any(), eq("cust@example.com"))).thenReturn(created);

        mockMvc.perform(post("/issues/report")
                        .with(csrf())
                        .param("atmId", "1")
                        .param("issueType", IssueType.CASH_UNAVAILABLE.name())
                        .param("description", "ATM did not dispense cash and showed empty tray."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/issues/my"));
    }

    @Test
    @WithMockUser(username = "cust@example.com", roles = "CUSTOMER")
    void submitIssue_invalidShortDescription_returnsReportViewWithErrors() throws Exception {
        when(issueService.getActiveAtmsForSelection()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/issues/report")
                        .with(csrf())
                        .param("atmId", "1")
                        .param("issueType", IssueType.OTHER.name())
                        .param("description", "Short"))
                .andExpect(status().isOk())
                .andExpect(view().name("issues/report-issue"))
                .andExpect(model().attributeHasFieldErrors("issueForm", "description"));
    }

    @Test
    @WithMockUser(username = "other@example.com", roles = "CUSTOMER")
    void viewIssueDetails_notOwner_returnsForbidden() throws Exception {
        when(issueService.getCustomerIssues("other@example.com")).thenReturn(Collections.emptyList());
        when(issueService.getCustomerIssueDetails(99L, "other@example.com"))
                .thenThrow(new UnauthorizedIssueAccessException("Unauthorized access."));

        mockMvc.perform(get("/issues/99"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("auth/access-denied"));
    }

    @Test
    @WithMockUser(username = "ops@example.com", roles = "OPS_ADMIN")
    void adminIssueQueue_asOpsAdmin_returnsManagementView() throws Exception {
        when(issueService.getAdminIssues(null, null)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/issues"))
                .andExpect(status().isOk())
                .andExpect(view().name("issues/issue-management"))
                .andExpect(model().attributeExists("issues", "statuses", "issueTypes"));
    }

    @Test
    @WithMockUser(username = "ops@example.com", roles = "OPS_ADMIN")
    void updateIssueStatus_validWithCsrf_redirectsToSelectedIssue() throws Exception {
        IssueViewDto updated = new IssueViewDto();
        updated.setIssueId(5L);
        updated.setReferenceNumber("ISS-20261216-0005");
        updated.setStatus(IssueStatus.IN_PROGRESS);

        when(issueService.updateIssueStatus(eq(5L), any(), eq("ops@example.com"))).thenReturn(updated);

        mockMvc.perform(post("/admin/issues/5/status")
                        .with(csrf())
                        .param("status", IssueStatus.IN_PROGRESS.name())
                        .param("resolutionNotes", "Technician dispatched."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/issues?selectedId=5"));
    }
}
