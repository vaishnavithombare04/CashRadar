package com.smartatm.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.smartatm.dto.AtmDetailsDto;
import com.smartatm.dto.AtmSearchResultDto;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.security.CustomUserDetailsService;
import com.smartatm.security.SecurityConfig;
import com.smartatm.service.AtmSearchService;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC and security tests for {@link AtmSearchController}.
 */
@WebMvcTest(AtmSearchController.class)
@Import(SecurityConfig.class)
class AtmSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AtmSearchService atmSearchService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void searchHome_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void searchHome_authenticated_rendersSearchPage() throws Exception {
        when(atmSearchService.getAllAvailableServices()).thenReturn(Collections.emptyList());
        when(atmSearchService.getRecentlyUpdatedActiveAtms(anyInt())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/atm-search"))
                .andExpect(model().attributeExists("criteria", "services", "statuses", "recentAtms"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void searchAtms_validPinCode_returnsResultsView() throws Exception {
        AtmSearchResultDto result = new AtmSearchResultDto();
        result.setAtmId(1L);
        result.setAtmCode("ATM-PUN-001");
        result.setBranchName("Kothrud Main Branch ATM");
        result.setPinCode("411038");
        result.setOperationalStatus(OperationalStatus.ACTIVE);
        result.setEstimatedCash(new BigDecimal("425000.00"));
        result.setFreshnessStatus(FreshnessStatus.RECENTLY_UPDATED);

        when(atmSearchService.getAllAvailableServices()).thenReturn(Collections.emptyList());
        when(atmSearchService.searchAtms(any()))
                .thenReturn(new PageImpl<>(List.of(result), PageRequest.of(0, 6), 1));

        mockMvc.perform(get("/atms/search").param("pinCode", "411038"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/atm-search-results"))
                .andExpect(model().attributeExists("resultsPage"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void searchAtms_unknownArea_returnsEmptyResultsPage() throws Exception {
        when(atmSearchService.getAllAvailableServices()).thenReturn(Collections.emptyList());
        when(atmSearchService.searchAtms(any())).thenReturn(Page.empty(PageRequest.of(0, 6)));

        mockMvc.perform(get("/atms/search").param("area", "UnknownArea"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/atm-search-results"))
                .andExpect(model().attributeExists("resultsPage"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void searchAtms_invalidPinCode_returnsSearchViewWithValidationError() throws Exception {
        when(atmSearchService.getAllAvailableServices()).thenReturn(Collections.emptyList());
        when(atmSearchService.getRecentlyUpdatedActiveAtms(anyInt())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/atms/search").param("pinCode", "ABC"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/atm-search"))
                .andExpect(model().attributeHasFieldErrors("criteria", "pinCode"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void atmDetails_activeAtm_returnsDetailsView() throws Exception {
        AtmDetailsDto details = new AtmDetailsDto();
        details.setAtmId(1L);
        details.setAtmCode("ATM-PUN-001");
        details.setBranchName("Kothrud Main Branch ATM");
        details.setOperationalStatus(OperationalStatus.ACTIVE);
        details.setFreshnessStatus(FreshnessStatus.NOT_AVAILABLE);

        when(atmSearchService.getActiveAtmDetails(1L)).thenReturn(details);

        mockMvc.perform(get("/atms/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/atm-details"))
                .andExpect(model().attributeExists("atm"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void atmDetails_missingOrInactiveAtm_returns404WithErrorMessage() throws Exception {
        when(atmSearchService.getActiveAtmDetails(999L))
                .thenThrow(new AtmNotFoundException("ATM not found or currently unavailable."));

        mockMvc.perform(get("/atms/999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("customer/atm-details"))
                .andExpect(model().attributeExists("notFoundError"));
    }
}
