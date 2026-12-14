package com.smartatm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Temporary Phase 2 controller to verify Spring MVC and JSP view resolution.
 * Will be superseded by the ATM Search home route in Phase 7/11.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("appTitle", "CashRadar — Smart ATM Cash Availability & Locator System");
        return "welcome";
    }
}

