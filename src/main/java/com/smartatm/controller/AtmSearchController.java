package com.smartatm.controller;

import com.smartatm.dto.AtmDetailsDto;
import com.smartatm.dto.AtmSearchCriteriaDto;
import com.smartatm.dto.AtmSearchResultDto;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.service.AtmSearchService;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

/**
 * Handles public and customer ATM locator routes:
 * home search page (/), search results (/atms/search), and ATM details (/atms/{id}).
 */
@Controller
public class AtmSearchController {

    private static final int HOME_RECENT_ATMS_LIMIT = 6;

    private final AtmSearchService atmSearchService;

    public AtmSearchController(AtmSearchService atmSearchService) {
        this.atmSearchService = atmSearchService;
    }

    /**
     * Trims incoming String query parameters and converts empty strings to null
     * so optional filters and @Pattern validations behave consistently.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/")
    public String searchHome(Model model) {
        model.addAttribute("criteria", new AtmSearchCriteriaDto());
        populateFilterOptions(model);
        model.addAttribute("recentAtms", atmSearchService.getRecentlyUpdatedActiveAtms(HOME_RECENT_ATMS_LIMIT));
        return "customer/atm-search";
    }

    @GetMapping("/atms/search")
    public String searchAtms(
            @Valid @ModelAttribute("criteria") AtmSearchCriteriaDto criteria,
            BindingResult bindingResult,
            Model model) {

        populateFilterOptions(model);

        if (bindingResult.hasErrors()) {
            model.addAttribute("recentAtms", atmSearchService.getRecentlyUpdatedActiveAtms(HOME_RECENT_ATMS_LIMIT));
            return "customer/atm-search";
        }

        Page<AtmSearchResultDto> resultsPage = atmSearchService.searchAtms(criteria);
        model.addAttribute("resultsPage", resultsPage);
        return "customer/atm-search-results";
    }

    @GetMapping("/atms/{id}")
    public String atmDetails(@PathVariable("id") Long id, Model model) {
        AtmDetailsDto atmDetails = atmSearchService.getActiveAtmDetails(id);
        model.addAttribute("atm", atmDetails);
        return "customer/atm-details";
    }

    @ExceptionHandler(AtmNotFoundException.class)
    public ModelAndView handleAtmNotFound(AtmNotFoundException ex) {
        ModelAndView mav = new ModelAndView("customer/atm-details");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("notFoundError", ex.getMessage());
        return mav;
    }

    private void populateFilterOptions(Model model) {
        model.addAttribute("services", atmSearchService.getAllAvailableServices());
        model.addAttribute("statuses", OperationalStatus.values());
    }
}
