package com.smartatm.controller;

import com.smartatm.dto.RegisterDto;
import com.smartatm.exception.DuplicateEmailException;
import com.smartatm.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles authentication pages: login, customer registration, and access denied.
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerCustomer(
            @Valid @ModelAttribute("registerDto") RegisterDto registerDto,
            BindingResult bindingResult) {

        if (registerDto.getPassword() != null
                && !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.registerCustomer(registerDto);
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "error.email", ex.getMessage());
            return "auth/register";
        }

        return "redirect:/login?registered=true";
    }

    @GetMapping("/access-denied")
    public String accessDeniedPage() {
        return "auth/access-denied";
    }
}

