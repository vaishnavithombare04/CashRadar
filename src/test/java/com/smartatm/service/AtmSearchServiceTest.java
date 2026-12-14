package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.AtmDetailsDto;
import com.smartatm.dto.AtmSearchCriteriaDto;
import com.smartatm.dto.AtmSearchResultDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.AtmServiceType;
import com.smartatm.entity.CashDenomination;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.CashUpdateDetail;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.AtmServiceTypeRepository;
import com.smartatm.repository.CashUpdateRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Unit tests for {@link AtmSearchService} covering search by PIN, empty results,
 * service filtering, missing cash handling, pagination, and active-only ATM details.
 */
@ExtendWith(MockitoExtension.class)
class AtmSearchServiceTest {

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private AtmServiceTypeRepository atmServiceTypeRepository;

    @Mock
    private CashUpdateRepository cashUpdateRepository;

    private CashFreshnessService cashFreshnessService;
    private AtmSearchService atmSearchService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24);
        atmSearchService = new AtmSearchService(
                atmRepository,
                atmServiceTypeRepository,
                cashUpdateRepository,
                cashFreshnessService);
    }

    @Test
    void searchAtms_validPinCode_returnsAtmWithCashEstimateAndFreshness() {
        Atm atm = buildActiveAtm(1L, "ATM-PUN-001", "Kothrud Main Branch ATM", "Pune", "Kothrud", "411038");
        AtmServiceType withdrawal = new AtmServiceType("Cash Withdrawal");
        withdrawal.setServiceId(1L);
        atm.setSupportedServices(Set.of(withdrawal));

        CashUpdate update = new CashUpdate();
        update.setCashUpdateId(10L);
        update.setAtm(atm);
        update.setTotalEstimatedCash(new BigDecimal("250000.00"));
        update.setUpdateTime(LocalDateTime.now().minusHours(2));

        AtmSearchCriteriaDto criteria = new AtmSearchCriteriaDto();
        criteria.setPinCode("411038");

        when(atmRepository.searchActiveAtms(
                eq(null), eq(null), eq("411038"), eq(OperationalStatus.ACTIVE),
                eq(false), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(atm), PageRequest.of(0, 6), 1));
        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(1L)))
                .thenReturn(List.of(update));

        Page<AtmSearchResultDto> result = atmSearchService.searchAtms(criteria);

        assertEquals(1, result.getTotalElements());
        AtmSearchResultDto dto = result.getContent().get(0);
        assertEquals("ATM-PUN-001", dto.getAtmCode());
        assertEquals(new BigDecimal("250000.00"), dto.getEstimatedCash());
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, dto.getFreshnessStatus());
        assertEquals(List.of("Cash Withdrawal"), dto.getSupportedServices());
    }

    @Test
    void searchAtms_unknownArea_returnsEmptyPage() {
        AtmSearchCriteriaDto criteria = new AtmSearchCriteriaDto();
        criteria.setArea("NonExistentAreaXYZ");

        when(atmRepository.searchActiveAtms(
                eq(null), eq("NonExistentAreaXYZ"), eq(null), eq(OperationalStatus.ACTIVE),
                eq(false), any(), any(Pageable.class)))
                .thenReturn(Page.empty(PageRequest.of(0, 6)));

        Page<AtmSearchResultDto> result = atmSearchService.searchAtms(criteria);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void searchAtms_withServiceFilter_passesServiceIdsToRepository() {
        Atm atm = buildActiveAtm(2L, "ATM-PUN-002", "FC Road ATM", "Pune", "Shivajinagar", "411004");
        AtmSearchCriteriaDto criteria = new AtmSearchCriteriaDto();
        criteria.setServiceIds(List.of(1L, 3L));

        when(atmRepository.searchActiveAtms(
                any(), any(), any(), any(),
                eq(true), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(atm), PageRequest.of(0, 6), 1));
        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(2L)))
                .thenReturn(Collections.emptyList());

        Page<AtmSearchResultDto> result = atmSearchService.searchAtms(criteria);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Collection<Long>> serviceIdsCaptor = ArgumentCaptor.forClass(Collection.class);
        verify(atmRepository).searchActiveAtms(
                eq(null), eq(null), eq(null), eq(OperationalStatus.ACTIVE),
                eq(true), serviceIdsCaptor.capture(), any(Pageable.class));

        assertEquals(List.of(1L, 3L), List.copyOf(serviceIdsCaptor.getValue()));
        AtmSearchResultDto dto = result.getContent().get(0);
        assertNull(dto.getEstimatedCash(), "Missing cash record must never be displayed as zero");
        assertEquals(FreshnessStatus.NOT_AVAILABLE, dto.getFreshnessStatus());
    }

    @Test
    void searchAtms_pagination_preservesRequestedPageAndTotalPages() {
        Atm atmOnPageTwo = buildActiveAtm(7L, "ATM-PUN-007", "Deccan ATM", "Pune", "Deccan", "411004");
        AtmSearchCriteriaDto criteria = new AtmSearchCriteriaDto();
        criteria.setCity("Pune");
        criteria.setPage(1);
        criteria.setSize(6);

        when(atmRepository.searchActiveAtms(
                eq("Pune"), eq(null), eq(null), eq(OperationalStatus.ACTIVE),
                anyBoolean(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(atmOnPageTwo), PageRequest.of(1, 6), 7));
        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(7L)))
                .thenReturn(Collections.emptyList());

        Page<AtmSearchResultDto> result = atmSearchService.searchAtms(criteria);

        assertEquals(1, result.getNumber());
        assertEquals(2, result.getTotalPages());
        assertEquals(7, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void getActiveAtmDetails_inactiveOrMissingAtm_throwsAtmNotFoundException() {
        when(atmRepository.findByAtmIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        assertThrows(AtmNotFoundException.class, () -> atmSearchService.getActiveAtmDetails(999L));
    }

    @Test
    void getActiveAtmDetails_activeAtmWithBreakdown_returnsSortedDenominations() {
        Atm atm = buildActiveAtm(1L, "ATM-PUN-001", "Kothrud Main Branch ATM", "Pune", "Kothrud", "411038");

        CashDenomination d100 = new CashDenomination(100, true);
        CashDenomination d500 = new CashDenomination(500, true);

        CashUpdate update = new CashUpdate();
        update.setCashUpdateId(25L);
        update.setAtm(atm);
        update.setTotalEstimatedCash(new BigDecimal("110000.00"));
        update.setRemarks("Verified refill");
        update.setUpdateTime(LocalDateTime.now().minusHours(1));

        CashUpdateDetail detail100 = new CashUpdateDetail();
        detail100.setDenomination(d100);
        detail100.setNoteCount(100);
        detail100.setEstimatedAmount(new BigDecimal("10000.00"));

        CashUpdateDetail detail500 = new CashUpdateDetail();
        detail500.setDenomination(d500);
        detail500.setNoteCount(200);
        detail500.setEstimatedAmount(new BigDecimal("100000.00"));

        update.setDetails(List.of(detail100, detail500));

        when(atmRepository.findByAtmIdAndActiveTrue(1L)).thenReturn(Optional.of(atm));
        when(cashUpdateRepository.findTopByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(1L))
                .thenReturn(Optional.of(update));

        AtmDetailsDto details = atmSearchService.getActiveAtmDetails(1L);

        assertNotNull(details);
        assertEquals("ATM-PUN-001", details.getAtmCode());
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, details.getFreshnessStatus());
        assertEquals(2, details.getDenominationBreakdowns().size());
        assertEquals(500, details.getDenominationBreakdowns().get(0).getDenominationValue());
        assertEquals(100, details.getDenominationBreakdowns().get(1).getDenominationValue());
    }

    private Atm buildActiveAtm(
            Long id, String code, String branch, String city, String area, String pinCode) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(code);
        atm.setBranchName(branch);
        atm.setAddressLine("Plot 10, Main Road");
        atm.setCity(city);
        atm.setArea(area);
        atm.setState("Maharashtra");
        atm.setPinCode(pinCode);
        atm.setOperationalStatus(OperationalStatus.ACTIVE);
        atm.setActive(true);
        return atm;
    }
}
