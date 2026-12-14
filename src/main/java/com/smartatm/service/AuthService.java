package com.smartatm.service;

import com.smartatm.dto.RegisterDto;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.exception.DuplicateEmailException;
import com.smartatm.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles customer registration and password hashing.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new customer account with BCrypt-encoded password and ROLE_CUSTOMER.
     */
    @Transactional
    public User registerCustomer(RegisterDto registerDto) {
        String normalizedEmail = registerDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(registerDto.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));
        user.setRole(Role.ROLE_CUSTOMER);
        user.setActive(true);

        return userRepository.save(user);
    }
}

