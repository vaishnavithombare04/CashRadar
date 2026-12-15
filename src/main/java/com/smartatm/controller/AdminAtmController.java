package com.smartatm.controller;

import com.smartatm.dto.AtmFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.DuplicateAtmCodeException;
import com.smartatm.service.AtmService;
import com.smartatm.service.AtmServiceTypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller for Operations & System Administrators to manage the ATM directory.
 * Protected under /admin/** by SecurityConfig (ROLE_OPS_ADMIN, ROLE_SYS_ADMIN).
 */
@Controller
@RequestMapping("/admin/atms")
public class AdminAtmController {

    private final AtmService atmService;
    private AtmServiceTypeService atmServiceTypeService;

    public AdminAtmController(AtmService atmService) {
        this.atmService = atmService;
    }

    @Autowired(required = false)
    public void setAtmServiceTypeService(AtmServiceTypeService atmServiceTypeService) {
        this.atmServiceTypeService = atmServiceTypeService;
    }

    @GetMapping
    public String listAtms(Model model) {
        model.addAttribute("atms", atmService.getAllAtms());
        model.addAttribute("statuses", OperationalStatus.values());
        return "atm/admin-atm-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("atmForm", new AtmFormDto());
        populateFormModel(model, false);
        return "atm/atm-add-edit";
    }

    @PostMapping("/new")
    public String createAtm(
            @Valid @ModelAttribute("atmForm") AtmFormDto atmForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            populateFormModel(model, false);
            return "atm/atm-add-edit";
        }

        try {
            Atm created = atmService.createAtm(atmForm);
            if (atmServiceTypeService != null) {
                atmServiceTypeService.assignServicesToAtm(created.getAtmId(), atmForm.getServiceIds());
            }
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "ATM '" + created.getAtmCode() + "' was added to the directory."
            );
            return "redirect:/admin/atms";
        } catch (DuplicateAtmCodeException ex) {
            bindingResult.rejectValue("atmCode", "error.atmCode", ex.getMessage());
            populateFormModel(model, false);
            return "atm/atm-add-edit";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            AtmFormDto atmForm = atmService.getAtmFormById(id);
            if (atmServiceTypeService != null) {
                atmForm.setServiceIds(atmServiceTypeService.getAssignedServiceIds(id));
            }
            model.addAttribute("atmForm", atmForm);
            populateFormModel(model, true);
            return "atm/atm-add-edit";
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/atms";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateAtm(
            @PathVariable Long id,
            @Valid @ModelAttribute("atmForm") AtmFormDto atmForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        atmForm.setAtmId(id);

        if (bindingResult.hasErrors()) {
            populateFormModel(model, true);
            return "atm/atm-add-edit";
        }

        try {
            Atm updated = atmService.updateAtm(id, atmForm);
            if (atmServiceTypeService != null) {
                atmServiceTypeService.assignServicesToAtm(updated.getAtmId(), atmForm.getServiceIds());
            }
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "ATM '" + updated.getAtmCode() + "' was updated successfully."
            );
            return "redirect:/admin/atms";
        } catch (DuplicateAtmCodeException ex) {
            bindingResult.rejectValue("atmCode", "error.atmCode", ex.getMessage());
            populateFormModel(model, true);
            return "atm/atm-add-edit";
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/atms";
        }
    }

    @PostMapping("/toggle/{id}")
    public String toggleAtmActive(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            Atm updated = atmService.toggleActive(id);
            String stateLabel = updated.isActive() ? "activated" : "deactivated (historical records preserved)";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "ATM '" + updated.getAtmCode() + "' has been " + stateLabel + "."
            );
        } catch (AtmNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/atms";
    }

    @PostMapping("/{id}/status")
    public String updateOperationalStatus(
            @PathVariable Long id,
            @RequestParam("operationalStatus") OperationalStatus operationalStatus,
            RedirectAttributes redirectAttributes) {
        try {
            Atm updated = atmService.updateOperationalStatus(id, operationalStatus);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Operational status for '" + updated.getAtmCode() + "' changed to "
                            + operationalStatus.getDisplayName() + "."
            );
        } catch (AtmNotFoundException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/atms";
    }

    private void populateFormModel(Model model, boolean isEdit) {
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("statuses", OperationalStatus.values());
        if (atmServiceTypeService != null) {
            model.addAttribute("allServices", atmServiceTypeService.getAllServices());
        }
    }
}
