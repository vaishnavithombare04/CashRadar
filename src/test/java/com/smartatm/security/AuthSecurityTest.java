package com.smartatm.security;

import static org.mockito.ArgumentMatchers.any;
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

import com.smartatm.controller.AuthController;
import com.smartatm.entity.User;
import com.smartatm.exception.DuplicateEmailException;
import com.smartatm.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;

/**
 * Web MVC & Spring Security tests for authentication routes, CSRF protection, and RBAC rules.
 */
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "smartatm.jwt.secret=CashRadarTestSecretKeyForJwt1234567890ABC"
})
class AuthSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;
    
    @MockBean
    private RoleBasedAuthenticationSuccessHandler successHandler;
    
    @Test
    void loginPage_isPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void registerPage_isPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    void registerPost_validWithCsrf_redirectsToLogin() throws Exception {
        when(authService.registerCustomer(any())).thenReturn(new User());

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Test Customer")
                        .param("email", "customer@example.com")
                        .param("password", "pass1234")
                        .param("confirmPassword", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));
    }

    @Test
    void registerPost_missingCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/register")
                        .param("fullName", "Test Customer")
                        .param("email", "customer@example.com")
                        .param("password", "pass1234")
                        .param("confirmPassword", "pass1234"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerPost_duplicateEmail_returnsRegisterViewWithError() throws Exception {
        when(authService.registerCustomer(any()))
                .thenThrow(new DuplicateEmailException("An account with this email already exists."));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Test Customer")
                        .param("email", "duplicate@example.com")
                        .param("password", "pass1234")
                        .param("confirmPassword", "pass1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerDto", "email"));
    }

    @Test
    void protectedIssueUrl_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/issues/my"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void adminUrl_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(roles = "OPS_ADMIN")
    void sysAdminUrl_asOpsAdmin_isForbidden() throws Exception {
        mockMvc.perform(get("/sysadmin/users"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }
}

