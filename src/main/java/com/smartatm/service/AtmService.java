package com.smartatm.service;

import com.smartatm.dto.AtmFormDto;
import com.smartatm.dto.AtmResponseDto;
import com.smartatm.entity.AtmServiceType;
import java.util.Objects;
import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.DuplicateAtmCodeException;
import com.smartatm.repository.AtmRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages ATM Master CRUD, operational status transitions, and soft activation/deactivation.
 * ATMs are never hard-deleted so historical cash updates, issues, and audit logs remain intact.
 */
@Service
public class AtmService {

    private static final Logger log = LoggerFactory.getLogger(AtmService.class);

    private final AtmRepository atmRepository;
    private final AuditService auditService;

    public AtmService(AtmRepository atmRepository, AuditService auditService) {
        this.atmRepository = atmRepository;
        this.auditService = auditService;
    }

    /**
     * Creates a new ATM record from validated form data after verifying atmCode uniqueness.
     */
    @Transactional
    public Atm createAtm(AtmFormDto formDto) {
        String normalizedCode = normalizeCode(formDto.getAtmCode());
        if (atmRepository.existsByAtmCode(normalizedCode)) {
            throw new DuplicateAtmCodeException("ATM code '" + normalizedCode + "' already exists.");
        }

        Atm atm = new Atm();
        applyFormToEntity(formDto, normalizedCode, atm);
        atm.setActive(true);

        Atm saved = atmRepository.save(atm);
        auditService.logAction(
                AuditService.ACTION_CREATE_ATM,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                "Created ATM " + saved.getAtmCode()
                        + " [branch=" + saved.getBranchName()
                        + ", city=" + saved.getCity()
                        + ", pinCode=" + saved.getPinCode()
                        + ", status=" + saved.getOperationalStatus()
                        + ", active=" + saved.isActive() + "]"
        );
        log.info("Created ATM id={} code={} status={}", saved.getAtmId(), saved.getAtmCode(), saved.getOperationalStatus());
        return saved;
    }

    /**
     * Entity-based overload preserved for existing REST endpoint compatibility.
     */
    @Transactional
    public Atm createAtm(Atm atm) {
        return createAtm(toFormDto(atm));
    }

    @Transactional(readOnly = true)
    public List<Atm> getAllAtms() {
        return atmRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Atm getAtmById(Long id) {
        return findAtmOrThrow(id);
    }

    @Transactional(readOnly = true)
    public AtmFormDto getAtmFormById(Long id) {
        return toFormDto(findAtmOrThrow(id));
    }

    /**
     * Updates an existing ATM record while ensuring the new atmCode does not collide with another ATM.
     */
    @Transactional
    public Atm updateAtm(Long id, AtmFormDto formDto) {
        Atm existingAtm = findAtmOrThrow(id);
        String normalizedCode = normalizeCode(formDto.getAtmCode());

        if (atmRepository.existsByAtmCodeAndAtmIdNot(normalizedCode, existingAtm.getAtmId())) {
            throw new DuplicateAtmCodeException("ATM code '" + normalizedCode + "' already exists.");
        }

        String previousCode = existingAtm.getAtmCode();
        String previousBranch = existingAtm.getBranchName();
        String previousCity = existingAtm.getCity();
        String previousPinCode = existingAtm.getPinCode();
        OperationalStatus previousStatus = existingAtm.getOperationalStatus();
        applyFormToEntity(formDto, normalizedCode, existingAtm);

        Atm saved = atmRepository.save(existingAtm);
        String updateDetails = "Updated ATM " + saved.getAtmCode()
                + " [code: " + previousCode + " -> " + saved.getAtmCode()
                + ", branch: " + previousBranch + " -> " + saved.getBranchName()
                + ", city: " + previousCity + " -> " + saved.getCity()
                + ", pinCode: " + previousPinCode + " -> " + saved.getPinCode() + "]";
        auditService.logAction(
                AuditService.ACTION_UPDATE_ATM,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                updateDetails
        );

        if (previousStatus != saved.getOperationalStatus()) {
            auditService.logAction(
                    AuditService.ACTION_ATM_STATUS_CHANGE,
                    AuditService.ENTITY_ATM,
                    saved.getAtmId(),
                    "ATM " + saved.getAtmCode() + " operational status changed from "
                            + previousStatus + " to " + saved.getOperationalStatus()
            );
            log.info("Updated ATM id={} status {} -> {}", saved.getAtmId(), previousStatus, saved.getOperationalStatus());
        } else {
            log.info("Updated ATM id={} code={}", saved.getAtmId(), saved.getAtmCode());
        }
        return saved;
    }

    /**
     * Entity-based overload preserved for existing REST endpoint compatibility.
     */
    @Transactional
    public Atm updateAtm(Long id, Atm updatedAtm) {
        return updateAtm(id, toFormDto(updatedAtm));
    }

    /**
     * Updates only the operational status (ACTIVE, OUT_OF_SERVICE, TEMPORARILY_CLOSED) of an ATM.
     */
    @Transactional
    public Atm updateOperationalStatus(Long id, OperationalStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Operational status must not be null.");
        }
        Atm existingAtm = findAtmOrThrow(id);
        OperationalStatus previousStatus = existingAtm.getOperationalStatus();
        existingAtm.setOperationalStatus(newStatus);

        Atm saved = atmRepository.save(existingAtm);
        auditService.logAction(
                AuditService.ACTION_ATM_STATUS_CHANGE,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                "ATM " + saved.getAtmCode() + " operational status changed from "
                        + previousStatus + " to " + saved.getOperationalStatus()
        );
        log.info("Changed ATM id={} operationalStatus {} -> {}", saved.getAtmId(), previousStatus, newStatus);
        return saved;
    }

    /**
     * Toggles the active flag (soft activate/deactivate) without deleting historical records.
     */
    @Transactional
    public Atm toggleActive(Long id) {
        Atm existingAtm = findAtmOrThrow(id);
        boolean nextActive = !existingAtm.isActive();
        existingAtm.setActive(nextActive);

        Atm saved = atmRepository.save(existingAtm);
        String action = nextActive ? AuditService.ACTION_ACTIVATE_ATM : AuditService.ACTION_DEACTIVATE_ATM;
        String verb = nextActive ? "Activated" : "Deactivated";
        auditService.logAction(
                action,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                verb + " ATM " + saved.getAtmCode() + " [active: " + (!nextActive) + " -> " + nextActive
                        + "; historical cash updates, issues, and audit logs preserved]"
        );
        log.info("Toggled ATM id={} active={}", saved.getAtmId(), nextActive);
        return saved;
    }

    @Transactional
    public Atm deactivateAtm(Long id) {
        Atm existingAtm = findAtmOrThrow(id);
        if (!existingAtm.isActive()) {
            throw new IllegalStateException("ATM is already deactivated.");
        }
        existingAtm.setActive(false);

        Atm saved = atmRepository.save(existingAtm);
        auditService.logAction(
                AuditService.ACTION_DEACTIVATE_ATM,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                "Deactivated ATM " + saved.getAtmCode()
                        + " [active: true -> false; historical cash updates, issues, and audit logs preserved]"
        );
        log.info("Deactivated ATM id={} code={}", saved.getAtmId(), saved.getAtmCode());
        return saved;
    }

    @Transactional
    public Atm activateAtm(Long id) {
        Atm existingAtm = findAtmOrThrow(id);
        if (existingAtm.isActive()) {
            throw new IllegalStateException("ATM is already active.");
        }
        existingAtm.setActive(true);

        Atm saved = atmRepository.save(existingAtm);
        auditService.logAction(
                AuditService.ACTION_ACTIVATE_ATM,
                AuditService.ENTITY_ATM,
                saved.getAtmId(),
                "Activated ATM " + saved.getAtmCode() + " [active: false -> true]"
        );
        log.info("Activated ATM id={} code={}", saved.getAtmId(), saved.getAtmCode());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Atm> getAllActiveAtms() {
        return atmRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Atm> getAtmsByStatus(OperationalStatus status) {
        return atmRepository.findByOperationalStatus(status);
    }

    private Atm findAtmOrThrow(Long id) {
        return atmRepository.findById(id)
                .orElseThrow(() -> new AtmNotFoundException("ATM not found with id: " + id));
    }

    private void applyFormToEntity(AtmFormDto dto, String normalizedCode, Atm target) {
        target.setAtmCode(normalizedCode);
        target.setBranchName(trimRequired(dto.getBranchName()));
        target.setAddressLine(trimRequired(dto.getAddressLine()));
        target.setArea(trimRequired(dto.getArea()));
        target.setCity(trimRequired(dto.getCity()));
        target.setState(trimRequired(dto.getState()));
        target.setPinCode(trimRequired(dto.getPinCode()));
        target.setContactDetails(trimToNull(dto.getContactDetails()));
        target.setOperationalStatus(
                dto.getOperationalStatus() != null ? dto.getOperationalStatus() : OperationalStatus.ACTIVE
        );
    }

    private AtmFormDto toFormDto(Atm atm) {
        AtmFormDto dto = new AtmFormDto();
        dto.setAtmId(atm.getAtmId());
        dto.setAtmCode(atm.getAtmCode());
        dto.setBranchName(atm.getBranchName());
        dto.setAddressLine(atm.getAddressLine());
        dto.setArea(atm.getArea());
        dto.setCity(atm.getCity());
        dto.setState(atm.getState());
        dto.setPinCode(atm.getPinCode());
        dto.setContactDetails(atm.getContactDetails());
        dto.setOperationalStatus(atm.getOperationalStatus() != null ? atm.getOperationalStatus() : OperationalStatus.ACTIVE);
        dto.setActive(atm.isActive());
        return dto;
    }

    private String normalizeCode(String atmCode) {
        return atmCode == null ? "" : atmCode.trim().toUpperCase();
    }

    private String trimRequired(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

@Transactional(readOnly = true)
public List<AtmResponseDto> getAllAtmResponses() {

    return atmRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toAtmResponseDto)
            .toList();
}

@Transactional(readOnly = true)
public AtmResponseDto getAtmResponseById(Long id) {

    Atm atm = findAtmOrThrow(id);

    return toAtmResponseDto(atm);
}

private AtmResponseDto toAtmResponseDto(Atm atm) {

    List<String> serviceNames = atm.getSupportedServices() == null
            ? List.of()
            : atm.getSupportedServices()
                    .stream()
                    .map(AtmServiceType::getServiceName)
                    .filter(Objects::nonNull)
                    .sorted()
                    .toList();

    return new AtmResponseDto(
            atm.getAtmId(),
            atm.getAtmCode(),
            atm.getBranchName(),
            atm.getAddressLine(),
            atm.getArea(),
            atm.getCity(),
            atm.getState(),
            atm.getPinCode(),
            atm.getContactDetails(),
            atm.getOperationalStatus(),
            atm.isActive(),
            atm.getCreatedAt(),
            serviceNames
    );
}

}
