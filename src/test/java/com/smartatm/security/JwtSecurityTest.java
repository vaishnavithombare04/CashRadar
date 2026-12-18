
package com.smartatm.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.smartatm.controller.AtmController;
import com.smartatm.dto.AtmResponseDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.User;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.enums.Role;
import com.smartatm.service.AtmService;
import com.smartatm.service.AtmServiceTypeService;

@WebMvcTest(AtmController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "smartatm.jwt.secret=CashRadarTestSecretKeyForJwt1234567890ABC"
})
class JwtSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private AtmService atmService;

    @MockBean
    private AtmServiceTypeService atmServiceTypeService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private RoleBasedAuthenticationSuccessHandler successHandler;

    private static final String VALID_ATM_JSON = """
        {
            "atmCode": "ATM-TEST-1",
            "branchName": "Test Branch",
            "addressLine": "1 Test Road",
            "area": "Test Area",
            "city": "Mumbai",
            "state": "Maharashtra",
            "pinCode": "400001",
            "operationalStatus": "ACTIVE",
            "serviceIds": []
        }
        """;

    @Test
    void jwtUtil_generatesAndValidatesToken() {

        String token = jwtUtil.generateToken(
                "user@cashradar.com",
                "ROLE_CUSTOMER",
                10L
        );

        assertTrue(jwtUtil.isTokenValid(token));

        assertEquals(
                "user@cashradar.com",
                jwtUtil.extractEmail(token)
        );

        assertFalse(jwtUtil.isTokenValid(token + "tampered"));
    }

    @Test
    void apiAtms_withoutJwt_isUnauthorized() throws Exception {

        mockMvc.perform(get("/api/atms"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void apiAtmsGet_withValidCustomerJwt_succeeds() throws Exception {

        User customer = buildUser(
                10L,
                "customer@cashradar.com",
                Role.ROLE_CUSTOMER
        );

        when(customUserDetailsService.loadUserByUsername(
                "customer@cashradar.com"
        )).thenReturn(new CustomUserDetails(customer));

        when(atmService.getAllAtmResponses())
                .thenReturn(Collections.emptyList());

        String token = jwtUtil.generateToken(
                "customer@cashradar.com",
                "ROLE_CUSTOMER",
                10L
        );

        mockMvc.perform(get("/api/atms")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void apiAtmsPost_withCustomerJwt_isForbidden() throws Exception {

        User customer = buildUser(
                10L,
                "customer@cashradar.com",
                Role.ROLE_CUSTOMER
        );

        when(customUserDetailsService.loadUserByUsername(
                "customer@cashradar.com"
        )).thenReturn(new CustomUserDetails(customer));

        String token = jwtUtil.generateToken(
                "customer@cashradar.com",
                "ROLE_CUSTOMER",
                10L
        );

        mockMvc.perform(post("/api/atms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ATM_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void apiAtmsPost_withOpsAdminJwt_succeeds() throws Exception {

        User opsAdmin = buildUser(
                20L,
                "ops@cashradar.com",
                Role.ROLE_OPS_ADMIN
        );

        when(customUserDetailsService.loadUserByUsername(
                "ops@cashradar.com"
        )).thenReturn(new CustomUserDetails(opsAdmin));

        Atm createdAtm = new Atm();
        createdAtm.setAtmId(1L);

        when(atmService.createAtm(any(com.smartatm.dto.AtmFormDto.class)))
                .thenReturn(createdAtm);

        AtmResponseDto response = new AtmResponseDto(
                1L,
                "ATM-TEST-1",
                "Test Branch",
                "1 Test Road",
                "Test Area",
                "Mumbai",
                "Maharashtra",
                "400001",
                null,
                OperationalStatus.ACTIVE,
                true,
                LocalDateTime.now(),
                Collections.emptyList()
        );

        when(atmService.getAtmResponseById(1L))
                .thenReturn(response);

        String token = jwtUtil.generateToken(
                "ops@cashradar.com",
                "ROLE_OPS_ADMIN",
                20L
        );

        mockMvc.perform(post("/api/atms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ATM_JSON))
                .andExpect(status().isCreated());
    }

    private User buildUser(Long id, String email, Role role) {

        User user = new User();

        user.setUserId(id);
        user.setFullName("Test User");
        user.setEmail(email);
        user.setPasswordHash("encoded");
        user.setRole(role);
        user.setActive(true);

        return user;
    }
}
