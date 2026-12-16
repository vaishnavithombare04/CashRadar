package com.smartatm.controller;

import com.smartatm.dto.ApiLoginRequest;
import com.smartatm.dto.RegisterDto;
import com.smartatm.entity.User;
import com.smartatm.exception.DuplicateEmailException;
import com.smartatm.security.CustomUserDetails;
import com.smartatm.security.JwtUtil;
import com.smartatm.service.AuthService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST authentication controller for Postman / API clients.
 * Issues signed JWT tokens on /api/auth/login and registers customers on /api/auth/register.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AuthService authService;

    public AuthRestController(
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody ApiLoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().trim().toLowerCase(),
                            request.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(
                    userDetails.getUsername(),
                    userDetails.getRole().name(),
                    userDetails.getUserId()
            );

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("token", token);
            response.put("tokenType", "Bearer");
            response.put("expiresInMs", jwtUtil.getExpirationMs());
            response.put("email", userDetails.getUsername());
            response.put("fullName", userDetails.getFullName());
            response.put("role", userDetails.getRole().name());
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password."));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterDto registerDto) {
        if (registerDto.getPassword() == null
                || !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Passwords do not match."));
        }

        try {
            User saved = authService.registerCustomer(registerDto);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("userId", saved.getUserId());
            response.put("fullName", saved.getFullName());
            response.put("email", saved.getEmail());
            response.put("role", saved.getRole().name());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (DuplicateEmailException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }
}

