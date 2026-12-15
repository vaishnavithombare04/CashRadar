package com.smartatm.controller;

import com.smartatm.dto.IssueReportDto;
import com.smartatm.dto.IssueStatusUpdateDto;
import com.smartatm.dto.IssueViewDto;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.IssueNotFoundException;
import com.smartatm.exception.UnauthorizedIssueAccessException;
import com.smartatm.service.IssueService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles customer ATM issue reporting (/issues/**) and administrator issue queue
 * management (/admin/issues/**).
 */
@Controller
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/issues/report")
    public String showReportForm(
            @RequestParam(value = "atmId", required = false) Long atmId,
            Model model) {
        IssueReportDto form = new IssueReportDto();
        form.setAtmId(atmId);
        model.addAttribute("issueForm", form);
        populateCustomerFormModel(model);
        return "issues/report-issue";
    }

    @PostMapping("/issues/report")
    public String submitIssue(
            @Valid @ModelAttribute("issueForm") IssueReportDto issueForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            populateCustomerFormModel(model);
            return "issues/report-issue";
        }

        try {
            IssueViewDto created = issueService.submitIssue(issueForm, authentication.getName());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Complaint submitted successfully! Reference Number: " + created.getReferenceNumber());
            return "redirect:/issues/my";
        } catch (AtmNotFoundException ex) {
            bindingResult.rejectValue("atmId", "error.atmId", ex.getMessage());
            populateCustomerFormModel(model);
            return "issues/report-issue";
        }
    }

    @GetMapping("/issues/my")
    public String listMyIssues(
            @RequestParam(value = "selectedId", required = false) Long selectedId,
            Authentication authentication,
            Model model) {
        String email = authentication.getName();
        List<IssueViewDto> myIssues = issueService.getCustomerIssues(email);
        model.addAttribute("issues", myIssues);

        if (selectedId != null) {
            model.addAttribute("selectedIssue", issueService.getCustomerIssueDetails(selectedId, email));
        }

        return "issues/my-issues";
    }

    @GetMapping("/issues/{id}")
    public String viewMyIssueDetails(
            @PathVariable("id") Long id,
            Authentication authentication,
            Model model) {
        String email = authentication.getName();
        model.addAttribute("issues", issueService.getCustomerIssues(email));
        model.addAttribute("selectedIssue", issueService.getCustomerIssueDetails(id, email));
        return "issues/my-issues";
    }

    @GetMapping("/admin/issues")
    public String manageIssues(
            @RequestParam(value = "status", required = false) IssueStatus statusFilter,
            @RequestParam(value = "issueType", required = false) IssueType typeFilter,
            @RequestParam(value = "selectedId", required = false) Long selectedId,
            Model model) {
        populateAdminQueueModel(model, statusFilter, typeFilter);

        if (selectedId != null) {
            IssueViewDto selected = issueService.getAdminIssueDetails(selectedId);
            model.addAttribute("selectedIssue", selected);
            IssueStatusUpdateDto updateForm = new IssueStatusUpdateDto();
            updateForm.setStatus(selected.getStatus());
            updateForm.setResolutionNotes(selected.getResolutionNotes());
            model.addAttribute("statusUpdateForm", updateForm);
        }

        return "issues/issue-management";
    }

    @PostMapping("/admin/issues/{id}/status")
    public String updateIssueStatus(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("statusUpdateForm") IssueStatusUpdateDto statusUpdateForm,
            BindingResult bindingResult,
            @RequestParam(value = "filterStatus", required = false) IssueStatus filterStatus,
            @RequestParam(value = "filterType", required = false) IssueType filterType,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            populateAdminQueueModel(model, filterStatus, filterType);
            model.addAttribute("selectedIssue", issueService.getAdminIssueDetails(id));
            return "issues/issue-management";
        }

        try {
            IssueViewDto updated = issueService.updateIssueStatus(id, statusUpdateForm, authentication.getName());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Complaint " + updated.getReferenceNumber() + " updated to "
                            + updated.getStatus().getDisplayName() + ".");
            return "redirect:/admin/issues?selectedId=" + id;
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("resolutionNotes", "error.resolutionNotes", ex.getMessage());
            populateAdminQueueModel(model, filterStatus, filterType);
            model.addAttribute("selectedIssue", issueService.getAdminIssueDetails(id));
            return "issues/issue-management";
        }
    }

    @ExceptionHandler(UnauthorizedIssueAccessException.class)
    public ModelAndView handleUnauthorizedIssueAccess(UnauthorizedIssueAccessException ex) {
        ModelAndView mav = new ModelAndView("auth/access-denied");
        mav.setStatus(HttpStatus.FORBIDDEN);
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(IssueNotFoundException.class)
    public ModelAndView handleIssueNotFound(IssueNotFoundException ex, HttpServletRequest request) {
        boolean isAdminPath = request != null && request.getRequestURI().startsWith("/admin");
        ModelAndView mav = new ModelAndView(isAdminPath ? "issues/issue-management" : "issues/my-issues");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("errorMessage", ex.getMessage());
        if (isAdminPath) {
            mav.addObject("issues", issueService.getAdminIssues(null, null));
            mav.addObject("statuses", IssueStatus.values());
            mav.addObject("issueTypes", IssueType.values());
        }
        return mav;
    }

    private void populateCustomerFormModel(Model model) {
        model.addAttribute("activeAtms", issueService.getActiveAtmsForSelection());
        model.addAttribute("issueTypes", IssueType.values());
    }

    private void populateAdminQueueModel(Model model, IssueStatus statusFilter, IssueType typeFilter) {
        model.addAttribute("issues", issueService.getAdminIssues(statusFilter, typeFilter));
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("selectedType", typeFilter);
        model.addAttribute("statuses", IssueStatus.values());
        model.addAttribute("issueTypes", IssueType.values());
    }
}
