package com.smartatm.service;

import com.smartatm.dto.CashUpdateFormDto;

import com.smartatm.entity.Atm;
import com.smartatm.entity.CashDenomination;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.CashUpdateDetail;
import com.smartatm.entity.User;

import com.smartatm.enums.CashTransactionType;
import com.smartatm.enums.FreshnessStatus;

import com.smartatm.exception.AtmNotFoundException;

import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.CashDenominationRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles denomination-wise cash availability updates,
 * deposits, withdrawals, cumulative cash calculations
 * and immutable cash update history.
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

    /**
     * Retrieves ATM details for cash management.
     */
    @Transactional(readOnly = true)
    public Atm getAtmForCashManagement(Long atmId) {

        return atmRepository.findById(atmId)
                .orElseThrow(() ->
                        new AtmNotFoundException(
                                "ATM not found with id: " + atmId));
    }

    /**
     * Prepares the cash update form with active denominations.
     * Admin enters the number of notes to deposit or withdraw.
     */
    @Transactional(readOnly = true)
    public CashUpdateFormDto prepareCashUpdateForm(Long atmId) {

        getAtmForCashManagement(atmId);

        List<CashDenomination> activeDenominations =
                denominationRepository
                        .findByActiveTrueOrderByDenominationValueAsc();

        CashUpdateFormDto formDto = new CashUpdateFormDto();

        formDto.setAtmId(atmId);

        List<CashUpdateFormDto.DenominationEntryDto> entries =
                activeDenominations.stream()
                        .map(d -> new CashUpdateFormDto.DenominationEntryDto(
                                d.getDenominationId(),
                                d.getDenominationValue(),
                                0
                        ))
                        .toList();

        formDto.setEntries(entries);

        return formDto;
    }

    /**
     * Records a new immutable CashUpdate snapshot.
     *
     * CASH_DEPOSIT:
     * Adds submitted notes to the previous balance.
     *
     * CASH_WITHDRAWAL:
     * Removes submitted notes from the previous balance.
     *
     * Previous snapshots are never modified.
     */
    @Transactional
    public CashUpdate recordCashUpdate(
            Long atmId,
            CashUpdateFormDto formDto,
            Long adminUserId) {

        // 1. Validate form
        if (formDto == null) {
            throw new IllegalArgumentException(
                    "Cash update form must not be null.");
        }

        if (formDto.getTransactionType() == null) {
            throw new IllegalArgumentException(
                    "Please select a transaction type.");
        }

        if (formDto.getEntries() == null
                || formDto.getEntries().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one denomination count must be submitted.");
        }

        // 2. Fetch ATM
        Atm atm = getAtmForCashManagement(atmId);

        // 3. Fetch active denominations
        List<CashDenomination> activeDenominations =
                denominationRepository
                        .findByActiveTrueOrderByDenominationValueAsc();

        Map<Long, CashDenomination> denomById =
                activeDenominations.stream()
                        .collect(Collectors.toMap(
                                CashDenomination::getDenominationId,
                                Function.identity()
                        ));

        // 4. Fetch previous snapshot
        CashUpdate previousUpdate = cashUpdateRepository
                .findTopByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(atmId)
                .orElse(null);

        // 5. Get previous denomination-wise note counts
        Map<Long, Integer> previousNoteCounts =
                previousUpdate == null
                        ? Map.of()
                        : previousUpdate.getDetails().stream()
                                .collect(Collectors.toMap(
                                        detail -> detail.getDenomination()
                                                .getDenominationId(),
                                        CashUpdateDetail::getNoteCount
                                ));

        // 6. Fetch admin user
        User updatedBy = adminUserId != null
                ? userRepository.findById(adminUserId).orElse(null)
                : null;

        // 7. Create a new snapshot
        CashUpdate cashUpdate = new CashUpdate();

        cashUpdate.setAtm(atm);
        cashUpdate.setUpdatedBy(updatedBy);
        cashUpdate.setTransactionType(formDto.getTransactionType());
        cashUpdate.setRemarks(trimToNull(formDto.getRemarks()));
        cashUpdate.setUpdateTime(LocalDateTime.now());

        BigDecimal totalEstimatedCash = BigDecimal.ZERO;
        BigDecimal transactionAmount = BigDecimal.ZERO;

        // Prevent duplicate denomination submissions
        Set<Long> processedDenominations = new HashSet<>();

        // 8. Process each denomination
        for (CashUpdateFormDto.DenominationEntryDto entry
                : formDto.getEntries()) {

            if (entry == null || entry.getDenominationId() == null) {
                throw new IllegalArgumentException(
                        "Denomination ID must not be null.");
            }

            Long denominationId = entry.getDenominationId();

            if (!processedDenominations.add(denominationId)) {
                throw new IllegalArgumentException(
                        "Duplicate denomination submitted: "
                                + denominationId);
            }

            // Validate denomination
            CashDenomination denom = denomById.get(denominationId);

            if (denom == null) {
                throw new IllegalArgumentException(
                        "Invalid or inactive denomination ID: "
                                + denominationId);
            }

            // Number of notes to deposit or withdraw
            Integer submittedNotes = entry.getNoteCount();

            if (submittedNotes == null || submittedNotes < 0) {
                throw new IllegalArgumentException(
                        "Note count for ₹"
                                + denom.getDenominationValue()
                                + " must be a non-negative whole number.");
            }

            int transactionNotes = submittedNotes;

            // Previous notes available
            int previousNotes = previousNoteCounts.getOrDefault(
                    denominationId,
                    0
            );

            // 9. Calculate resulting notes
            int resultingNotes;

            if (formDto.getTransactionType()
                    == CashTransactionType.CASH_DEPOSIT) {

                // Add deposited notes
                resultingNotes = Math.addExact(
                        previousNotes,
                        transactionNotes
                );

            } else if (formDto.getTransactionType()
                    == CashTransactionType.CASH_WITHDRAWAL) {

                // Prevent withdrawal beyond available notes
                if (transactionNotes > previousNotes) {
                    throw new IllegalArgumentException(
                            "Insufficient notes of denomination ₹"
                                    + denom.getDenominationValue()
                                    + ". Available: "
                                    + previousNotes
                                    + ", requested: "
                                    + transactionNotes
                    );
                }

                // Subtract withdrawn notes
                resultingNotes = previousNotes - transactionNotes;

            } else {
                throw new IllegalArgumentException(
                        "Invalid cash transaction type.");
            }

            // 10. Calculate resulting denomination amount
            BigDecimal denominationValue = BigDecimal.valueOf(
                    denom.getDenominationValue()
            );

            BigDecimal estimatedAmount = denominationValue.multiply(
                    BigDecimal.valueOf(resultingNotes)
            );

            // Calculate amount moved in this transaction
            BigDecimal movedAmount = denominationValue.multiply(
                    BigDecimal.valueOf(transactionNotes)
            );

            // Add to resulting ATM balance
            totalEstimatedCash = totalEstimatedCash.add(estimatedAmount);

            // Add to transaction amount
            transactionAmount = transactionAmount.add(movedAmount);

            // 11. Create denomination snapshot detail
            CashUpdateDetail detail = new CashUpdateDetail();

            detail.setCashUpdate(cashUpdate);
            detail.setDenomination(denom);
            detail.setNoteCount(resultingNotes);
            detail.setEstimatedAmount(estimatedAmount);

            cashUpdate.getDetails().add(detail);
        }

        // 12. Reject a transaction with no cash movement
        if (transactionAmount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException(
                    "Transaction must contain at least one note.");
        }

        // 13. Set resulting ATM balance
        cashUpdate.setTotalEstimatedCash(totalEstimatedCash);

        // 14. Save new immutable snapshot
        CashUpdate saved = cashUpdateRepository.save(cashUpdate);

        // 15. Audit logging
        String transactionLabel =
                formDto.getTransactionType() == CashTransactionType.CASH_DEPOSIT
                        ? "Cash deposit"
                        : "Cash withdrawal";

        auditService.logAction(
                ACTION_UPDATE_CASH,
                "CASH_UPDATE",
                saved.getCashUpdateId(),
                transactionLabel
                        + " of ₹" + transactionAmount
                        + " recorded for ATM "
                        + atm.getAtmCode()
                        + ". Resulting cash balance: ₹"
                        + totalEstimatedCash
        );

        return saved;
    }

    /**
     * Retrieves complete cash update history for an ATM.
     */
    @Transactional(readOnly = true)
    public List<CashUpdate> getCashUpdateHistory(Long atmId) {

        getAtmForCashManagement(atmId);

        return cashUpdateRepository
                .findByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(atmId);
    }

    /**
     * Evaluates freshness of the latest cash update.
     */
    @Transactional(readOnly = true)
    public FreshnessStatus evaluateLatestFreshness(
            List<CashUpdate> history) {

        if (history == null || history.isEmpty()) {
            return FreshnessStatus.NOT_AVAILABLE;
        }

        return cashFreshnessService.evaluateFreshness(
                history.get(0).getUpdateTime()
        );
    }

    /**
     * Trims remarks and converts empty strings to null.
     */
    private String trimToNull(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }
}