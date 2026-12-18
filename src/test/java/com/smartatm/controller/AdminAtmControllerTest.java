package com.smartatm.controller;

import static org.mockito.ArgumentMatchers.any;
import org.springframework.boot.test.mock.mockito.MockBean;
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

import com.smartatm.dto.AtmFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.DuplicateAtmCodeException;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.AtmService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC & Spring Security tests for AdminAtmController routes, validation, CSRF, and RBAC.
 */
@WebMvcTest(AdminAtmController.class)
@Import(SecurityConfig.class)
class AdminAtmControllerTest {
	@MockBean
	private RoleBasedAuthenticationSuccessHandler successHandler;
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AtmService atmService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void listAtms_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/atms"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void listAtms_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/atms"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void listAtms_asOpsAdmin_returnsListView() throws Exception {
        when(atmService.getAllAtms()).thenReturn(List.of());

        mockMvc.perform(get("/admin/atms"))
                .andExpect(status().isOk())
                .andExpect(view().name("atm/admin-atm-list"))
                .andExpect(model().attributeExists("atms", "statuses"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void createAtmPost_validWithCsrf_redirectsToList() throws Exception {
        Atm created = new Atm();
        created.setAtmId(1L);
        created.setAtmCode("ATM-MUM-001");
        when(atmService.createAtm(any(AtmFormDto.class))).thenReturn(created);

        mockMvc.perform(post("/admin/atms/new")
                        .with(csrf())
                        .param("atmCode", "ATM-MUM-001")
                        .param("branchName", "Andheri West")
                        .param("addressLine", "Shop 4, SV Road")
                        .param("area", "Andheri West")
                        .param("city", "Mumbai")
                        .param("state", "Maharashtra")
                        .param("pinCode", "400058")
                        .param("operationalStatus", "ACTIVE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/atms"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void createAtmPost_missingCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/admin/atms/new")
                        .param("atmCode", "ATM-MUM-001"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void createAtmPost_invalidPinCode_returnsFormWithValidationError() throws Exception {
        mockMvc.perform(post("/admin/atms/new")
                        .with(csrf())
                        .param("atmCode", "ATM-MUM-001")
                        .param("branchName", "Andheri West")
                        .param("addressLine", "Shop 4, SV Road")
                        .param("area", "Andheri West")
                        .param("city", "Mumbai")
                        .param("state", "Maharashtra")
                        .param("pinCode", "123")
                        .param("operationalStatus", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(view().name("atm/atm-add-edit"))
                .andExpect(model().attributeHasFieldErrors("atmForm", "pinCode"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void createAtmPost_duplicateCode_returnsFormWithAtmCodeError() throws Exception {
        when(atmService.createAtm(any(AtmFormDto.class)))
                .thenThrow(new DuplicateAtmCodeException("ATM code 'ATM-MUM-001' already exists."));

        mockMvc.perform(post("/admin/atms/new")
                        .with(csrf())
                        .param("atmCode", "ATM-MUM-001")
                        .param("branchName", "Andheri West")
                        .param("addressLine", "Shop 4, SV Road")
                        .param("area", "Andheri West")
                        .param("city", "Mumbai")
                        .param("state", "Maharashtra")
                        .param("pinCode", "400058")
                        .param("operationalStatus", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(view().name("atm/atm-add-edit"))
                .andExpect(model().attributeHasFieldErrors("atmForm", "atmCode"));
    }

    @Test
    @WithMockUser(roles = "SYS_ADMIN")
    void toggleAtm_asSysAdmin_togglesAndRedirects() throws Exception {
        Atm toggled = new Atm();
        toggled.setAtmId(3L);
        toggled.setAtmCode("ATM-MUM-003");
        toggled.setActive(false);
        when(atmService.toggleActive(eq(3L))).thenReturn(toggled);

        mockMvc.perform(post("/admin/atms/toggle/3").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/atms"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void updateStatus_validStatus_redirectsToList() throws Exception {
        Atm updated = new Atm();
        updated.setAtmId(3L);
        updated.setAtmCode("ATM-MUM-003");
        updated.setOperationalStatus(OperationalStatus.OUT_OF_SERVICE);
        when(atmService.updateOperationalStatus(3L, OperationalStatus.OUT_OF_SERVICE)).thenReturn(updated);

        mockMvc.perform(post("/admin/atms/3/status")
                        .with(csrf())
                        .param("operationalStatus", "OUT_OF_SERVICE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/atms"));
    }
}
