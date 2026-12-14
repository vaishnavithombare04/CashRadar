package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.RegisterDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.exception.DuplicateEmailException;
import com.smartatm.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Unit tests for AuthService registration, password encoding, and duplicate email handling.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    void registerCustomer_validInput_encodesPasswordAndAssignsCustomerRole() {
        RegisterDto dto = new RegisterDto();
        dto.setFullName("Vaish Customer");
        dto.setEmail("  Vaish@Example.com ");
        dto.setPassword("secret123");
        dto.setConfirmPassword("secret123");

        when(userRepository.existsByEmailIgnoreCase("vaish@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = authService.registerCustomer(dto);

        assertEquals("Vaish Customer", saved.getFullName());
        assertEquals("vaish@example.com", saved.getEmail());
        assertEquals(Role.ROLE_CUSTOMER, saved.getRole());
        assertTrue(saved.isActive());
        assertNotEquals("secret123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("secret123", saved.getPasswordHash()));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerCustomer_duplicateEmail_throwsDuplicateEmailException() {
        RegisterDto dto = new RegisterDto();
        dto.setFullName("Vaish Customer");
        dto.setEmail("vaish@example.com");
        dto.setPassword("secret123");
        dto.setConfirmPassword("secret123");

        when(userRepository.existsByEmailIgnoreCase("vaish@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.registerCustomer(dto));
        verify(userRepository, never()).save(any(User.class));
    }
}

