package com.smartatm.service;

import com.smartatm.dto.AtmReportSummaryDto;
import com.smartatm.dto.CashReportSummaryDto;
import com.smartatm.dto.IssueReportSummaryDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashUpdate;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.AuditLogRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.IssueReportRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Generates all 9 operational and administrative reports for CashRadar:
 * ATMs by city, area, operational status; stale/missing cash updates;
 * cash estimates by ATM and denomination; complaints by type and status;
 * and administrative audit activity summaries.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final AtmRepository atmRepository;
    private final CashUpdateRepository cashUpdateRepository;
    private final IssueReportRepository issueReportRepository;
    private final AuditLogRepository auditLogRepository;
    private final CashFreshnessService cashFreshnessService;

    public ReportService(
            AtmRepository atmRepository,
            CashUpdateRepository cashUpdateRepository,
            IssueReportRepository issueReportRepository,
            AuditLogRepository auditLogRepository,
            CashFreshnessService cashFreshnessService) {
        this.atmRepository = atmRepository;
        this.cashUpdateRepository = cashUpdateRepository;
        this.issueReportRepository = issueReportRepository;
        this.auditLogRepository = auditLogRepository;
        this.cashFreshnessService = cashFreshnessService;
    }

    /**
     * Generates Reports 1, 2, and 3 (ATMs by city, area, operational status)
     * along with a stale/missing cash count summary.
     */
    public AtmReportSummaryDto generateAtmReport() {
        AtmReportSummaryDto report = new AtmReportSummaryDto();

        long activeDir = atmRepository.countByActiveTrue();
        long inactiveDir = atmRepository.countByActiveFalse();
        report.setActiveDirectoryAtms(activeDir);
        report.setInactiveDirectoryAtms(inactiveDir);
        report.setTotalAtms(activeDir + inactiveDir);

        List<AtmReportSummaryDto.CityCountRow> cityRows = atmRepository.countAtmsByCity().stream()
                .map(row -> new AtmReportSummaryDto.CityCountRow(
                        asString(row[0]),
                        asLong(row[1]),
                        asLong(row[2])))
                .toList();
        report.setByCity(cityRows);

        List<AtmReportSummaryDto.AreaCountRow> areaRows = atmRepository.countAtmsByArea().stream()
                .map(row -> new AtmReportSummaryDto.AreaCountRow(
                        asString(row[0]),
                        asString(row[1]),
                        asLong(row[2]),
                        asLong(row[3])))
                .toList();
        report.setByArea(areaRows);

        Map<OperationalStatus, Long> statusCounts = new EnumMap<>(OperationalStatus.class);
        for (OperationalStatus status : OperationalStatus.values()) {
            statusCounts.put(status, 0L);
        }
        for (Object[] row : atmRepository.countActiveAtmsByOperationalStatus()) {
            OperationalStatus status = (OperationalStatus) row[0];
            if (status != null) {
                statusCounts.put(status, asLong(row[1]));
            }
        }

        List<AtmReportSummaryDto.StatusCountRow> statusRows = new ArrayList<>();
        for (OperationalStatus status : OperationalStatus.values()) {
            statusRows.add(new AtmReportSummaryDto.StatusCountRow(status, statusCounts.get(status)));
        }
        report.setByOperationalStatus(statusRows);
        report.setActiveOperationalCount(statusCounts.get(OperationalStatus.ACTIVE));
        report.setOutOfServiceCount(statusCounts.get(OperationalStatus.OUT_OF_SERVICE));
        report.setTemporarilyClosedCount(statusCounts.get(OperationalStatus.TEMPORARILY_CLOSED));

        CashReportSummaryDto cashSummary = generateCashReport();
        report.setStaleOrMissingCashCount(
                cashSummary.getOutdatedCount() + cashSummary.getMissingUpdateCount());

        return report;
    }

    /**
     * Generates Reports 4, 5, and 6 (outdated/missing cash updates, cash estimates by ATM,
     * and latest cash estimates aggregated by denomination).
     */
    public CashReportSummaryDto generateCashReport() {
        CashReportSummaryDto report = new CashReportSummaryDto();
        report.setFreshnessHours(cashFreshnessService.getFreshnessHours());

        List<Atm> activeAtms = atmRepository.findByActiveTrue().stream()
                .sorted(Comparator.comparing(Atm::getAtmCode, String.CASE_INSENSITIVE_ORDER))
                .toList();
        report.setTotalActiveAtms(activeAtms.size());

        Map<Long, CashUpdate> latestByAtmId = loadLatestCashByAtmId(activeAtms);

        List<CashReportSummaryDto.AtmCashSummaryRow> allRows = new ArrayList<>();
        List<CashReportSummaryDto.AtmCashSummaryRow> staleOrMissingRows = new ArrayList<>();
        List<Long> latestCashUpdateIds = new ArrayList<>();

        long recentCount = 0;
        long outdatedCount = 0;
        long missingCount = 0;
        BigDecimal grandTotalCash = BigDecimal.ZERO;

        for (Atm atm : activeAtms) {
            CashUpdate latest = latestByAtmId.get(atm.getAtmId());
            CashReportSummaryDto.AtmCashSummaryRow row = new CashReportSummaryDto.AtmCashSummaryRow();
            row.setAtmId(atm.getAtmId());
            row.setAtmCode(atm.getAtmCode());
            row.setBranchName(atm.getBranchName());
            row.setCity(atm.getCity());
            row.setArea(atm.getArea());
            row.setOperationalStatus(atm.getOperationalStatus());

            if (latest != null) {
                FreshnessStatus freshness = cashFreshnessService.evaluateFreshness(latest.getUpdateTime());
                row.setEstimatedCash(latest.getTotalEstimatedCash());
                row.setFormattedLastUpdated(formatTimestamp(latest.getUpdateTime()));
                row.setFreshnessStatus(freshness);
                row.setRemarks(latest.getRemarks());

                if (latest.getTotalEstimatedCash() != null) {
                    grandTotalCash = grandTotalCash.add(latest.getTotalEstimatedCash());
                }
                if (latest.getCashUpdateId() != null) {
                    latestCashUpdateIds.add(latest.getCashUpdateId());
                }

                if (freshness == FreshnessStatus.RECENTLY_UPDATED) {
                    recentCount++;
                } else {
                    outdatedCount++;
                    staleOrMissingRows.add(row);
                }
            } else {
                row.setEstimatedCash(null);
                row.setFormattedLastUpdated("No Update Recorded");
                row.setFreshnessStatus(FreshnessStatus.NOT_AVAILABLE);
                missingCount++;
                staleOrMissingRows.add(row);
            }

            allRows.add(row);
        }

        report.setRecentlyUpdatedCount(recentCount);
        report.setOutdatedCount(outdatedCount);
        report.setMissingUpdateCount(missingCount);
        report.setTotalEstimatedCashAcrossAtms(grandTotalCash);
        report.setCashByAtm(allRows);
        report.setStaleOrMissingAtms(staleOrMissingRows);

        if (!latestCashUpdateIds.isEmpty()) {
            List<CashReportSummaryDto.DenominationTotalRow> denomRows = cashUpdateRepository
                    .sumDenominationBreakdownForUpdates(latestCashUpdateIds)
                    .stream()
                    .map(r -> new CashReportSummaryDto.DenominationTotalRow(
                            asInt(r[0]),
                            asLong(r[1]),
                            asBigDecimal(r[2])))
                    .toList();
            report.setCashByDenomination(denomRows);
        }

        return report;
    }

    /**
     * Generates Reports 7, 8, and 9 (complaints by type, complaints by status,
     * and administrative audit activity summary).
     */
    public IssueReportSummaryDto generateIssueAndAuditReport() {
        IssueReportSummaryDto report = new IssueReportSummaryDto();

        Map<IssueType, Long> typeCounts = new EnumMap<>(IssueType.class);
        for (IssueType type : IssueType.values()) {
            typeCounts.put(type, 0L);
        }
        for (Object[] row : issueReportRepository.countIssuesByType()) {
            IssueType type = (IssueType) row[0];
            if (type != null) {
                typeCounts.put(type, asLong(row[1]));
            }
        }

        List<IssueReportSummaryDto.TypeCountRow> typeRows = new ArrayList<>();
        for (IssueType type : IssueType.values()) {
            typeRows.add(new IssueReportSummaryDto.TypeCountRow(type, typeCounts.get(type)));
        }
        report.setByType(typeRows);

        Map<IssueStatus, Long> statusCounts = new EnumMap<>(IssueStatus.class);
        for (IssueStatus status : IssueStatus.values()) {
            statusCounts.put(status, 0L);
        }
        long totalComplaints = 0;
        for (Object[] row : issueReportRepository.countIssuesByStatus()) {
            IssueStatus status = (IssueStatus) row[0];
            long count = asLong(row[1]);
            if (status != null) {
                statusCounts.put(status, count);
                totalComplaints += count;
            }
        }

        List<IssueReportSummaryDto.StatusCountRow> statusRows = new ArrayList<>();
        for (IssueStatus status : IssueStatus.values()) {
            statusRows.add(new IssueReportSummaryDto.StatusCountRow(status, statusCounts.get(status)));
        }
        report.setByStatus(statusRows);
        report.setTotalComplaints(totalComplaints);
        report.setOpenCount(statusCounts.get(IssueStatus.OPEN));
        report.setInProgressCount(statusCounts.get(IssueStatus.IN_PROGRESS));
        report.setResolvedCount(statusCounts.get(IssueStatus.RESOLVED));

        long totalAuditEvents = 0;
        List<IssueReportSummaryDto.AuditActivityRow> auditRows = new ArrayList<>();
        for (Object[] row : auditLogRepository.summarizeAuditActivities()) {
            long count = asLong(row[2]);
            totalAuditEvents += count;
            LocalDateTime lastOccurred = row[3] instanceof LocalDateTime dt ? dt : null;
            auditRows.add(new IssueReportSummaryDto.AuditActivityRow(
                    asString(row[0]),
                    asString(row[1]),
                    count,
                    formatTimestamp(lastOccurred)));
        }
        report.setTotalAuditEvents(totalAuditEvents);
        report.setAuditActivities(auditRows);

        return report;
    }

    private Map<Long, CashUpdate> loadLatestCashByAtmId(List<Atm> activeAtms) {
        if (activeAtms.isEmpty()) {
            return Map.of();
        }
        List<Long> atmIds = activeAtms.stream().map(Atm::getAtmId).filter(Objects::nonNull).toList();
        if (atmIds.isEmpty()) {
            return Map.of();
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

    private String formatTimestamp(LocalDateTime timestamp) {
        return timestamp != null ? timestamp.format(DISPLAY_DATE_FORMAT) : "-";
    }

    private String asString(Object value) {
        return value != null ? value.toString() : "-";
    }

    private long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }

    private int asInt(Object value) {
        return value instanceof Number number ? number.intValue() : 0;
    }

    private BigDecimal asBigDecimal(Object value) {
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return BigDecimal.ZERO;
    }
}
