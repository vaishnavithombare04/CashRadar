package com.smartatm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Temporary Phase 2 controller preserved on /welcome after '/' was
 * superseded by {@link AtmSearchController} in Module 3.
 */
@Controller
public class HomeController {

    @GetMapping("/welcome")
    public String home(Model model) {
        model.addAttribute("appTitle", "CashRadar — Smart ATM Cash Availability & Locator System");
        return "welcome";
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "common/about";
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "common/contact";
    }
}

