package com.smartatm.service;

import com.smartatm.dto.CashUpdateFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashDenomination;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.CashUpdateDetail;
import com.smartatm.entity.User;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.CashDenominationRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles denomination-wise cash availability updates, server-side total calculations,
 * and immutable cash update history retrieval.
 */
@Service
public class CashAvailabilityService {

    public static final String ACTION_UPDATE_CASH = "UPDATE_CASH";

    private final AtmRepository atmRepository;
    private final CashDenominationRepository denominationRepository;
    private final CashUpdateRepository cashUpdateRepository;
    private final UserRepository userRepository;
    private final CashFreshnessService cashFreshnessService;
    private final AuditService auditService;

    public CashAvailabilityService(
            AtmRepository atmRepository,
            CashDenominationRepository denominationRepository,
            CashUpdateRepository cashUpdateRepository,
            UserRepository userRepository,
            CashFreshnessService cashFreshnessService,
            AuditService auditService) {
        this.atmRepository = atmRepository;
        this.denominationRepository = denominationRepository;
        this.cashUpdateRepository = cashUpdateRepository;
        this.userRepository = userRepository;
        this.cashFreshnessService = cashFreshnessService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Atm getAtmForCashManagement(Long atmId) {
        return atmRepository.findById(atmId)
                .orElseThrow(() -> new AtmNotFoundException("ATM not found with id: " + atmId));
    }

    @Transactional(readOnly = true)
    public CashUpdateFormDto prepareCashUpdateForm(Long atmId) {
        getAtmForCashManagement(atmId);
        List<CashDenomination> activeDenominations = denominationRepository.findByActiveTrueOrderByDenominationValueAsc();

        CashUpdateFormDto formDto = new CashUpdateFormDto();
        formDto.setAtmId(atmId);
        List<CashUpdateFormDto.DenominationEntryDto> entries = activeDenominations.stream()
                .map(d -> new CashUpdateFormDto.DenominationEntryDto(d.getDenominationId(), d.getDenominationValue(), 0))
                .toList();
        formDto.setEntries(entries);
        return formDto;
    }

    /**
     * Records a new immutable CashUpdate snapshot and its denomination breakdown.
     * Previous cash updates are never overwritten.
     */
    @Transactional
    public CashUpdate recordCashUpdate(Long atmId, CashUpdateFormDto formDto, Long adminUserId) {
        Atm atm = getAtmForCashManagement(atmId);

        if (formDto == null || formDto.getEntries() == null || formDto.getEntries().isEmpty()) {
            throw new IllegalArgumentException("At least one denomination count must be submitted.");
        }

        List<CashDenomination> activeDenominations = denominationRepository.findByActiveTrueOrderByDenominationValueAsc();
        Map<Long, CashDenomination> denomById = activeDenominations.stream()
                .collect(Collectors.toMap(CashDenomination::getDenominationId, Function.identity()));

        User updatedBy = adminUserId != null
                ? userRepository.findById(adminUserId).orElse(null)
                : null;

        CashUpdate cashUpdate = new CashUpdate();
        cashUpdate.setAtm(atm);
        cashUpdate.setUpdatedBy(updatedBy);
        cashUpdate.setRemarks(trimToNull(formDto.getRemarks()));
        cashUpdate.setUpdateTime(LocalDateTime.now());

        BigDecimal totalEstimatedCash = BigDecimal.ZERO;

        for (CashUpdateFormDto.DenominationEntryDto entry : formDto.getEntries()) {
            if (entry.getDenominationId() == null) {
                throw new IllegalArgumentException("Denomination ID must not be null.");
            }
            CashDenomination denom = denomById.get(entry.getDenominationId());
            if (denom == null) {
                throw new IllegalArgumentException("Invalid or inactive denomination ID: " + entry.getDenominationId());
            }
            Integer noteCount = entry.getNoteCount();
            if (noteCount == null || noteCount < 0) {
                throw new IllegalArgumentException(
                        "Note count for ₹" + denom.getDenominationValue() + " must be a non-negative whole number.");
            }

            BigDecimal estimatedAmount = BigDecimal.valueOf(denom.getDenominationValue())
                    .multiply(BigDecimal.valueOf(noteCount));
            totalEstimatedCash = totalEstimatedCash.add(estimatedAmount);

            CashUpdateDetail detail = new CashUpdateDetail();
            detail.setCashUpdate(cashUpdate);
            detail.setDenomination(denom);
            detail.setNoteCount(noteCount);
            detail.setEstimatedAmount(estimatedAmount);
            cashUpdate.getDetails().add(detail);
        }

        cashUpdate.setTotalEstimatedCash(totalEstimatedCash);
        CashUpdate saved = cashUpdateRepository.save(cashUpdate);

        auditService.logAction(
                ACTION_UPDATE_CASH,
                "CASH_UPDATE",
                saved.getCashUpdateId(),
                "Recorded cash estimate ₹" + totalEstimatedCash + " for ATM " + atm.getAtmCode()
        );

        return saved;
    }

    @Transactional(readOnly = true)
    public List<CashUpdate> getCashUpdateHistory(Long atmId) {
        getAtmForCashManagement(atmId);
        return cashUpdateRepository.findByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(atmId);
    }

    @Transactional(readOnly = true)
    public FreshnessStatus evaluateLatestFreshness(List<CashUpdate> history) {
        if (history == null || history.isEmpty()) {
            return FreshnessStatus.NOT_AVAILABLE;
        }
        return cashFreshnessService.evaluateFreshness(history.get(0).getUpdateTime());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

