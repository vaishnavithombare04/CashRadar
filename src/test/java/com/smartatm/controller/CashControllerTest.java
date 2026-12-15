package com.smartatm.controller;

import static org.mockito.ArgumentMatchers.any;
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

import com.smartatm.dto.CashUpdateFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashUpdate;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.CashAvailabilityService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC & Spring Security tests for CashController routes, validation, CSRF, and RBAC.
 */
@WebMvcTest(CashController.class)
@Import(SecurityConfig.class)
class CashControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CashAvailabilityService cashAvailabilityService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void showCashUpdateForm_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/cash/update/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void showCashUpdateForm_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/cash/update/1"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void showCashUpdateForm_asOpsAdmin_returnsFormView() throws Exception {
        Atm atm = new Atm();
        atm.setAtmId(1L);
        atm.setAtmCode("ATM-PUN-001");

        CashUpdateFormDto formDto = new CashUpdateFormDto();
        formDto.setAtmId(1L);
        formDto.setEntries(List.of(new CashUpdateFormDto.DenominationEntryDto(1L, 100, 0)));

        when(cashAvailabilityService.getAtmForCashManagement(1L)).thenReturn(atm);
        when(cashAvailabilityService.prepareCashUpdateForm(1L)).thenReturn(formDto);

        mockMvc.perform(get("/admin/cash/update/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("cash/cash-update-form"))
                .andExpect(model().attributeExists("atm", "cashForm"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void submitCashUpdate_validWithCsrf_redirectsToHistory() throws Exception {
        CashUpdate saved = new CashUpdate();
        saved.setTotalEstimatedCash(new BigDecimal("40000"));
        when(cashAvailabilityService.recordCashUpdate(eq(1L), any(), any())).thenReturn(saved);

        mockMvc.perform(post("/admin/cash/update/1")
                        .with(csrf())
                        .param("entries[0].denominationId", "1")
                        .param("entries[0].denominationValue", "100")
                        .param("entries[0].noteCount", "100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/cash/history/1"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void submitCashUpdate_negativeNoteCount_returnsFormWithErrors() throws Exception {
        Atm atm = new Atm();
        atm.setAtmId(1L);
        when(cashAvailabilityService.getAtmForCashManagement(1L)).thenReturn(atm);

        mockMvc.perform(post("/admin/cash/update/1")
                        .with(csrf())
                        .param("entries[0].denominationId", "1")
                        .param("entries[0].denominationValue", "100")
                        .param("entries[0].noteCount", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("cash/cash-update-form"))
                .andExpect(model().hasErrors());
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void submitCashUpdate_missingCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/admin/cash/update/1")
                        .param("entries[0].denominationId", "1")
                        .param("entries[0].noteCount", "10"))
                .andExpect(status().isForbidden());
    }
}

