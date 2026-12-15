package com.smartatm.controller;

import com.smartatm.dto.CashUpdateFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashUpdate;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.security.CustomUserDetails;
import com.smartatm.service.CashAvailabilityService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller for Operations & System Administrators to update
 * denomination-wise ATM cash estimates and view immutable cash update history.
 * Protected under /admin/** by SecurityConfig.
 */
@Controller
@RequestMapping("/admin/cash")
public class CashController {

    private final CashAvailabilityService cashAvailabilityService;

    public CashController(CashAvailabilityService cashAvailabilityService) {
        this.cashAvailabilityService = cashAvailabilityService;
    }

    @GetMapping("/update/{atmId}")
    public String showCashUpdateForm(
            @PathVariable Long atmId,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Atm atm = cashAvailabilityService.getAtmForCashManagement(atmId);
            CashUpdateFormDto cashForm = cashAvailabilityService.prepareCashUpdateForm(atmId);
            model.addAttribute("atm", atm);
            model.addAttribute("cashForm", cashForm);
            return "cash/cash-update-form";
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/atms";
        }
    }

    @PostMapping("/update/{atmId}")
    public String submitCashUpdate(
            @PathVariable Long atmId,
            @Valid @ModelAttribute("cashForm") CashUpdateFormDto cashForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        cashForm.setAtmId(atmId);

        if (bindingResult.hasErrors()) {
            model.addAttribute("atm", cashAvailabilityService.getAtmForCashManagement(atmId));
            return "cash/cash-update-form";
        }

        try {
            Long adminUserId = extractUserId(authentication);
            CashUpdate saved = cashAvailabilityService.recordCashUpdate(atmId, cashForm, adminUserId);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Estimated cash update saved (Total: ₹" + saved.getTotalEstimatedCash() + ")."
            );
            return "redirect:/admin/cash/history/" + atmId;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("atm", cashAvailabilityService.getAtmForCashManagement(atmId));
            model.addAttribute("errorMessage", ex.getMessage());
            return "cash/cash-update-form";
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/atms";
        }
    }

    @GetMapping("/history/{atmId}")
    public String viewCashHistory(
            @PathVariable Long atmId,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Atm atm = cashAvailabilityService.getAtmForCashManagement(atmId);
            List<CashUpdate> history = cashAvailabilityService.getCashUpdateHistory(atmId);
            FreshnessStatus freshnessStatus = cashAvailabilityService.evaluateLatestFreshness(history);

            model.addAttribute("atm", atm);
            model.addAttribute("history", history);
            model.addAttribute("freshnessStatus", freshnessStatus);
            model.addAttribute("latestUpdate", history.isEmpty() ? null : history.get(0));
            return "cash/cash-update-history";
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/atms";
        }
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUserId();
        }
        return null;
    }
}

