package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.CashUpdateFormDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashDenomination;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.User;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.CashDenominationRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for Module 5 (CashAvailabilityService): calculations, validation,
 * history preservation, and freshness fallback.
 */
@ExtendWith(MockitoExtension.class)
class CashAvailabilityServiceTest {

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private CashDenominationRepository denominationRepository;

    @Mock
    private CashUpdateRepository cashUpdateRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    private CashFreshnessService cashFreshnessService;
    private CashAvailabilityService cashAvailabilityService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24);
        cashAvailabilityService = new CashAvailabilityService(
                atmRepository,
                denominationRepository,
                cashUpdateRepository,
                userRepository,
                cashFreshnessService,
                auditService
        );
    }

    @Test
    void recordCashUpdate_validCounts_calculatesTotalAndSavesNewSnapshot() {
        Atm atm = buildAtm(1L, "ATM-PUN-001");
        User admin = new User();
        admin.setUserId(5L);

        List<CashDenomination> denoms = buildStandardDenominations();
        when(atmRepository.findById(1L)).thenReturn(Optional.of(atm));
        when(denominationRepository.findByActiveTrueOrderByDenominationValueAsc()).thenReturn(denoms);
        when(userRepository.findById(5L)).thenReturn(Optional.of(admin));
        when(cashUpdateRepository.save(any(CashUpdate.class))).thenAnswer(inv -> {
            CashUpdate cu = inv.getArgument(0);
            cu.setCashUpdateId(77L);
            return cu;
        });

        CashUpdateFormDto form = new CashUpdateFormDto();
        form.setEntries(List.of(
                new CashUpdateFormDto.DenominationEntryDto(1L, 100, 100),
                new CashUpdateFormDto.DenominationEntryDto(2L, 200, 50),
                new CashUpdateFormDto.DenominationEntryDto(3L, 500, 40)
        ));
        form.setRemarks("Morning reload");

        CashUpdate saved = cashAvailabilityService.recordCashUpdate(1L, form, 5L);

        assertEquals(0, new BigDecimal("40000").compareTo(saved.getTotalEstimatedCash()));
        assertEquals(3, saved.getDetails().size());
        assertEquals(0, new BigDecimal("10000").compareTo(saved.getDetails().get(0).getEstimatedAmount()));
        assertEquals(0, new BigDecimal("10000").compareTo(saved.getDetails().get(1).getEstimatedAmount()));
        assertEquals(0, new BigDecimal("20000").compareTo(saved.getDetails().get(2).getEstimatedAmount()));
        verify(cashUpdateRepository).save(any(CashUpdate.class));
        verify(auditService).logAction(
                eq(CashAvailabilityService.ACTION_UPDATE_CASH),
                eq("CASH_UPDATE"),
                eq(77L),
                contains("ATM-PUN-001"));
    }

    @Test
    void recordCashUpdate_zeroCounts_succeedsWithZeroTotal() {
        Atm atm = buildAtm(1L, "ATM-PUN-001");
        List<CashDenomination> denoms = buildStandardDenominations();

        when(atmRepository.findById(1L)).thenReturn(Optional.of(atm));
        when(denominationRepository.findByActiveTrueOrderByDenominationValueAsc()).thenReturn(denoms);
        when(cashUpdateRepository.save(any(CashUpdate.class))).thenAnswer(inv -> inv.getArgument(0));

        CashUpdateFormDto form = new CashUpdateFormDto();
        form.setEntries(List.of(
                new CashUpdateFormDto.DenominationEntryDto(1L, 100, 0),
                new CashUpdateFormDto.DenominationEntryDto(2L, 200, 0),
                new CashUpdateFormDto.DenominationEntryDto(3L, 500, 0)
        ));

        CashUpdate saved = cashAvailabilityService.recordCashUpdate(1L, form, null);

        assertEquals(0, BigDecimal.ZERO.compareTo(saved.getTotalEstimatedCash()));
    }

    @Test
    void recordCashUpdate_negativeNoteCount_throwsAndNeverSaves() {
        Atm atm = buildAtm(1L, "ATM-PUN-001");
        List<CashDenomination> denoms = buildStandardDenominations();

        when(atmRepository.findById(1L)).thenReturn(Optional.of(atm));
        when(denominationRepository.findByActiveTrueOrderByDenominationValueAsc()).thenReturn(denoms);

        CashUpdateFormDto form = new CashUpdateFormDto();
        form.setEntries(List.of(
                new CashUpdateFormDto.DenominationEntryDto(1L, 100, -5)
        ));

        assertThrows(IllegalArgumentException.class,
                () -> cashAvailabilityService.recordCashUpdate(1L, form, null));
        verify(cashUpdateRepository, never()).save(any());
    }

    @Test
    void evaluateLatestFreshness_emptyHistory_returnsNotAvailable() {
        assertEquals(FreshnessStatus.NOT_AVAILABLE,
                cashAvailabilityService.evaluateLatestFreshness(Collections.emptyList()));
    }

    private Atm buildAtm(Long id, String code) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(code);
        return atm;
    }

    private List<CashDenomination> buildStandardDenominations() {
        CashDenomination d100 = new CashDenomination(100, true);
        d100.setDenominationId(1L);
        CashDenomination d200 = new CashDenomination(200, true);
        d200.setDenominationId(2L);
        CashDenomination d500 = new CashDenomination(500, true);
        d500.setDenominationId(3L);
        return List.of(d100, d200, d500);
    }
}

