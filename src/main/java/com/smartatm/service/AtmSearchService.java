package com.smartatm.service;

import com.smartatm.dto.AtmDetailsDto;
import com.smartatm.dto.AtmSearchCriteriaDto;
import com.smartatm.dto.AtmSearchResultDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.AtmServiceType;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.CashUpdateDetail;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.AtmServiceTypeRepository;
import com.smartatm.repository.CashUpdateRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for customer/public ATM searching, filtering, and detail retrieval.
 * Combines active ATM records with their latest cash estimates and freshness status.
 */
@Service
@Transactional(readOnly = true)
public class AtmSearchService {

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final AtmRepository atmRepository;
    private final AtmServiceTypeRepository atmServiceTypeRepository;
    private final CashUpdateRepository cashUpdateRepository;
    private final CashFreshnessService cashFreshnessService;

    public AtmSearchService(
            AtmRepository atmRepository,
            AtmServiceTypeRepository atmServiceTypeRepository,
            CashUpdateRepository cashUpdateRepository,
            CashFreshnessService cashFreshnessService) {
        this.atmRepository = atmRepository;
        this.atmServiceTypeRepository = atmServiceTypeRepository;
        this.cashUpdateRepository = cashUpdateRepository;
        this.cashFreshnessService = cashFreshnessService;
    }

    /**
     * Searches active ATMs matching the given criteria and attaches latest cash estimates
     * and freshness indicators to each result.
     */
    public Page<AtmSearchResultDto> searchAtms(AtmSearchCriteriaDto criteria) {
        AtmSearchCriteriaDto safeCriteria = criteria != null ? criteria : new AtmSearchCriteriaDto();

        String city = normalizeFilter(safeCriteria.getCity());
        String area = normalizeFilter(safeCriteria.getArea());
        String pinCode = normalizeFilter(safeCriteria.getPinCode());
        OperationalStatus status = safeCriteria.getOperationalStatus();

        List<Long> cleanServiceIds = safeCriteria.getServiceIds() == null
                ? Collections.emptyList()
                : safeCriteria.getServiceIds().stream().filter(Objects::nonNull).toList();
        boolean filterByServices = !cleanServiceIds.isEmpty();
        Collection<Long> queryServiceIds = filterByServices ? cleanServiceIds : List.of(-1L);

        int pageIndex = Math.max(0, safeCriteria.getPage());
        int pageSize = (safeCriteria.getSize() < 1 || safeCriteria.getSize() > 50) ? 6 : safeCriteria.getSize();
        Pageable pageable = PageRequest.of(
                pageIndex,
                pageSize,
                Sort.by("branchName").ascending().and(Sort.by("atmId").ascending()));

        Page<Atm> atmPage = atmRepository.searchActiveAtms(
                city, area, pinCode, status, filterByServices, queryServiceIds, pageable);

        Map<Long, CashUpdate> latestCashByAtmId = loadLatestCashMap(atmPage.getContent());
        return atmPage.map(atm -> toSearchResultDto(atm, latestCashByAtmId.get(atm.getAtmId())));
    }

    /**
     * Returns recently updated active ATMs for the public landing page.
     * Falls back to active operational ATMs if no cash updates have been recorded yet.
     */
    public List<AtmSearchResultDto> getRecentlyUpdatedActiveAtms(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 12));
        List<CashUpdate> recentUpdates = cashUpdateRepository.findLatestUpdatesForActiveAtms(
                PageRequest.of(0, safeLimit));

        if (!recentUpdates.isEmpty()) {
            return recentUpdates.stream()
                    .map(cu -> toSearchResultDto(cu.getAtm(), cu))
                    .toList();
        }

        List<Atm> activeAtms = atmRepository.findTop6ByActiveTrueAndOperationalStatusOrderByCreatedAtDesc(
                OperationalStatus.ACTIVE);
        return activeAtms.stream()
                .limit(safeLimit)
                .map(atm -> toSearchResultDto(atm, null))
                .toList();
    }

    /**
     * Retrieves full details for an active ATM, including its latest cash update and
     * denomination breakdown. Inactive or non-existent ATMs throw {@link AtmNotFoundException}.
     */
    public AtmDetailsDto getActiveAtmDetails(Long atmId) {
        if (atmId == null) {
            throw new AtmNotFoundException("ATM ID must be provided.");
        }

        Atm atm = atmRepository.findByAtmIdAndActiveTrue(atmId)
                .orElseThrow(() -> new AtmNotFoundException("ATM not found or currently unavailable."));

        CashUpdate latestUpdate = cashUpdateRepository
                .findTopByAtmAtmIdOrderByUpdateTimeDescCashUpdateIdDesc(atmId)
                .orElse(null);

        return toDetailsDto(atm, latestUpdate);
    }

    /**
     * Returns all master ATM service types ordered alphabetically for filter controls.
     */
    public List<AtmServiceType> getAllAvailableServices() {
        return atmServiceTypeRepository.findAllByOrderByServiceNameAsc();
    }

    private Map<Long, CashUpdate> loadLatestCashMap(List<Atm> atms) {
        if (atms == null || atms.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> atmIds = atms.stream().map(Atm::getAtmId).filter(Objects::nonNull).toList();
        if (atmIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<CashUpdate> updates = cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(atmIds);
        Map<Long, CashUpdate> latestByAtmId = new LinkedHashMap<>();
        for (CashUpdate update : updates) {
            if (update.getAtm() != null && update.getAtm().getAtmId() != null) {
                latestByAtmId.putIfAbsent(update.getAtm().getAtmId(), update);
            }
        }
        return latestByAtmId;
    }

    private AtmSearchResultDto toSearchResultDto(Atm atm, CashUpdate latestUpdate) {
        AtmSearchResultDto dto = new AtmSearchResultDto();
        dto.setAtmId(atm.getAtmId());
        dto.setAtmCode(atm.getAtmCode());
        dto.setBranchName(atm.getBranchName());
        dto.setAddressLine(atm.getAddressLine());
        dto.setArea(atm.getArea());
        dto.setCity(atm.getCity());
        dto.setState(atm.getState());
        dto.setPinCode(atm.getPinCode());
        dto.setContactDetails(atm.getContactDetails());
        dto.setOperationalStatus(atm.getOperationalStatus());
        dto.setSupportedServices(extractServiceNames(atm));

        if (latestUpdate != null) {
            LocalDateTime updateTime = latestUpdate.getUpdateTime();
            dto.setEstimatedCash(latestUpdate.getTotalEstimatedCash());
            dto.setLastUpdatedTime(updateTime);
            dto.setFormattedLastUpdated(formatTimestamp(updateTime));
            dto.setFreshnessStatus(cashFreshnessService.evaluateFreshness(updateTime));
        } else {
            dto.setEstimatedCash(null);
            dto.setLastUpdatedTime(null);
            dto.setFormattedLastUpdated("No Update Recorded");
            dto.setFreshnessStatus(FreshnessStatus.NOT_AVAILABLE);
        }

        return dto;
    }

    private AtmDetailsDto toDetailsDto(Atm atm, CashUpdate latestUpdate) {
        AtmDetailsDto dto = new AtmDetailsDto();
        dto.setAtmId(atm.getAtmId());
        dto.setAtmCode(atm.getAtmCode());
        dto.setBranchName(atm.getBranchName());
        dto.setAddressLine(atm.getAddressLine());
        dto.setArea(atm.getArea());
        dto.setCity(atm.getCity());
        dto.setState(atm.getState());
        dto.setPinCode(atm.getPinCode());
        dto.setContactDetails(atm.getContactDetails());
        dto.setOperationalStatus(atm.getOperationalStatus());
        dto.setSupportedServices(extractServiceNames(atm));

        if (latestUpdate != null) {
            LocalDateTime updateTime = latestUpdate.getUpdateTime();
            dto.setEstimatedCash(latestUpdate.getTotalEstimatedCash());
            dto.setLastUpdatedTime(updateTime);
            dto.setFormattedLastUpdated(formatTimestamp(updateTime));
            dto.setFreshnessStatus(cashFreshnessService.evaluateFreshness(updateTime));
            dto.setRemarks(latestUpdate.getRemarks());

            if (latestUpdate.getDetails() != null) {
                List<AtmDetailsDto.DenominationBreakdownDto> breakdowns = latestUpdate.getDetails().stream()
                        .filter(d -> d.getDenomination() != null)
                        .sorted(Comparator.comparing(
                                (CashUpdateDetail d) -> d.getDenomination().getDenominationValue(),
                                Comparator.reverseOrder()))
                        .map(d -> new AtmDetailsDto.DenominationBreakdownDto(
                                d.getDenomination().getDenominationValue(),
                                d.getNoteCount(),
                                d.getEstimatedAmount()))
                        .toList();
                dto.setDenominationBreakdowns(breakdowns);
            }
        } else {
            dto.setEstimatedCash(null);
            dto.setLastUpdatedTime(null);
            dto.setFormattedLastUpdated("No Update Recorded");
            dto.setFreshnessStatus(FreshnessStatus.NOT_AVAILABLE);
        }

        return dto;
    }

    private List<String> extractServiceNames(Atm atm) {
        if (atm.getSupportedServices() == null || atm.getSupportedServices().isEmpty()) {
            return Collections.emptyList();
        }
        return atm.getSupportedServices().stream()
                .map(AtmServiceType::getServiceName)
                .filter(Objects::nonNull)
                .sorted()
                .toList();
    }

    private String formatTimestamp(LocalDateTime timestamp) {
        return timestamp != null ? timestamp.format(DISPLAY_DATE_FORMAT) : "No Update Recorded";
    }

    private String normalizeFilter(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
