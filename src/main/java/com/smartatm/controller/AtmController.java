
package com.smartatm.controller;

import com.smartatm.dto.AtmFormDto;
import com.smartatm.dto.AtmResponseDto;
import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.service.AtmService;
import com.smartatm.service.AtmServiceTypeService;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/atms")
public class AtmController {

    private final AtmService atmService;
    private final AtmServiceTypeService atmServiceTypeService;

    public AtmController(
            AtmService atmService,
            AtmServiceTypeService atmServiceTypeService) {
        this.atmService = atmService;
        this.atmServiceTypeService = atmServiceTypeService;
    }

    // Get all ATMs
    @GetMapping
    public List<AtmResponseDto> getAllAtms() {
        return atmService.getAllAtmResponses();
    }

    // Get ATM by ID
    @GetMapping("/{id}")
    public AtmResponseDto getAtmById(@PathVariable Long id) {
        return atmService.getAtmResponseById(id);
    }

    // Create ATM
    @PostMapping
    public ResponseEntity<AtmResponseDto> createAtm(
            @Valid @RequestBody AtmFormDto atmForm) {

        Atm createdAtm = atmService.createAtm(atmForm);

        atmServiceTypeService.assignServicesToAtm(
                createdAtm.getAtmId(),
                atmForm.getServiceIds()
        );

        AtmResponseDto response =
                atmService.getAtmResponseById(createdAtm.getAtmId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdAtm.getAtmId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    // Update ATM
    @PutMapping("/{id}")
    public ResponseEntity<AtmResponseDto> updateAtm(
            @PathVariable Long id,
            @Valid @RequestBody AtmFormDto atmForm) {

        atmService.updateAtm(id, atmForm);

        atmServiceTypeService.assignServicesToAtm(
                id,
                atmForm.getServiceIds()
        );

        AtmResponseDto response = atmService.getAtmResponseById(id);

        return ResponseEntity.ok(response);
    }

    // Deactivate ATM
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<AtmResponseDto> deactivateAtm(
            @PathVariable Long id) {

        atmService.deactivateAtm(id);

        return ResponseEntity.ok(
                atmService.getAtmResponseById(id)
        );
    }

    // Activate ATM
    @PatchMapping("/{id}/activate")
    public ResponseEntity<AtmResponseDto> activateAtm(
            @PathVariable Long id) {

        atmService.activateAtm(id);

        return ResponseEntity.ok(
                atmService.getAtmResponseById(id)
        );
    }

    // Update operational status
    @PatchMapping("/{id}/status")
    public ResponseEntity<AtmResponseDto> updateOperationalStatus(
            @PathVariable Long id,
            @RequestParam OperationalStatus status) {

        atmService.updateOperationalStatus(id, status);

        return ResponseEntity.ok(
                atmService.getAtmResponseById(id)
        );
    }
}
