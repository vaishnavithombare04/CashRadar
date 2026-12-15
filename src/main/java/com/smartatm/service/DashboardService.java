package com.smartatm.service;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.DashboardSummaryDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashUpdate;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.enums.Role;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.IssueReportRepository;
import com.smartatm.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Computes live Operations Admin and System Admin dashboard metrics
 * from ATM, CashUpdate, IssueReport, User, and AuditLog repositories.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final int RECENT_CASH_LIMIT = 8;
    private static final int RECENT_AUDIT_LIMIT = 8;
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final AtmRepository atmRepository;
    private final CashUpdateRepository cashUpdateRepository;
    private final IssueReportRepository issueReportRepository;
    private final UserRepository userRepository;
    private final CashFreshnessService cashFreshnessService;
    private final AuditService auditService;

    public DashboardService(
            AtmRepository atmRepository,
            CashUpdateRepository cashUpdateRepository,
            IssueReportRepository issueReportRepository,
            UserRepository userRepository,
            CashFreshnessService cashFreshnessService,
            AuditService auditService) {
        this.atmRepository = atmRepository;
        this.cashUpdateRepository = cashUpdateRepository;
        this.issueReportRepository = issueReportRepository;
        this.userRepository = userRepository;
        this.cashFreshnessService = cashFreshnessService;
        this.auditService = auditService;
    }

    /**
     * Builds the live dashboard summary. Operations metrics are always populated;
     * user and audit activity metrics are populated when {@code includeSystemAdminMetrics} is true.
     */
    public DashboardSummaryDto buildDashboardSummary(boolean includeSystemAdminMetrics) {
        DashboardSummaryDto summary = new DashboardSummaryDto();

        populateAtmMetrics(summary);
        populateCashFreshnessMetrics(summary);
        populateComplaintMetrics(summary);
        populateRecentCashUpdates(summary);

        if (includeSystemAdminMetrics) {
            populateSystemAdminMetrics(summary);
        }

        return summary;
    }

    private void populateAtmMetrics(DashboardSummaryDto summary) {
        long activeDir = atmRepository.countByActiveTrue();
        long inactiveDir = atmRepository.countByActiveFalse();
        summary.setActiveDirectoryAtms(activeDir);
        summary.setInactiveDirectoryAtms(inactiveDir);
        summary.setTotalAtms(activeDir + inactiveDir);

        Map<OperationalStatus, Long> statusCounts = new EnumMap<>(OperationalStatus.class);
        for (OperationalStatus status : OperationalStatus.values()) {
            statusCounts.put(status, 0L);
        }
        for (Object[] row : atmRepository.countActiveAtmsByOperationalStatus()) {
            if (row != null && row[0] instanceof OperationalStatus status) {
                statusCounts.put(status, asLong(row[1]));
            }
        }

        summary.setActiveAtms(statusCounts.get(OperationalStatus.ACTIVE));
        summary.setOutOfServiceAtms(statusCounts.get(OperationalStatus.OUT_OF_SERVICE));
        summary.setTemporarilyClosedAtms(statusCounts.get(OperationalStatus.TEMPORARILY_CLOSED));
    }

    private void populateCashFreshnessMetrics(DashboardSummaryDto summary) {
        summary.setFreshnessHours(cashFreshnessService.getFreshnessHours());

        List<Atm> activeAtms = atmRepository.findByActiveTrue();
        if (activeAtms.isEmpty()) {
            summary.setStaleCashUpdatesCount(0L);
            summary.setMissingCashUpdatesCount(0L);
            return;
        }

        List<Long> atmIds = activeAtms.stream()
                .map(Atm::getAtmId)
                .filter(Objects::nonNull)
                .toList();

        Map<Long, CashUpdate> latestByAtmId = new LinkedHashMap<>();
        if (!atmIds.isEmpty()) {
            for (CashUpdate update : cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(atmIds)) {
                if (update.getAtm() != null && update.getAtm().getAtmId() != null) {
                    latestByAtmId.putIfAbsent(update.getAtm().getAtmId(), update);
                }
            }
        }

        long outdatedCount = 0;
        long missingCount = 0;
        for (Atm atm : activeAtms) {
            CashUpdate latest = latestByAtmId.get(atm.getAtmId());
            FreshnessStatus freshness = cashFreshnessService.evaluateFreshness(latest);
            if (freshness == FreshnessStatus.OUTDATED) {
                outdatedCount++;
            } else if (freshness == FreshnessStatus.NOT_AVAILABLE) {
                missingCount++;
            }
        }

        summary.setStaleCashUpdatesCount(outdatedCount);
        summary.setMissingCashUpdatesCount(missingCount);
    }

    private void populateComplaintMetrics(DashboardSummaryDto summary) {
        Map<IssueStatus, Long> issueCounts = new EnumMap<>(IssueStatus.class);
        for (IssueStatus status : IssueStatus.values()) {
            issueCounts.put(status, 0L);
        }
        for (Object[] row : issueReportRepository.countIssuesByStatus()) {
            if (row != null && row[0] instanceof IssueStatus status) {
                issueCounts.put(status, asLong(row[1]));
            }
        }

        summary.setOpenComplaintsCount(issueCounts.get(IssueStatus.OPEN));
        summary.setInProgressComplaintsCount(issueCounts.get(IssueStatus.IN_PROGRESS));
        summary.setResolvedComplaintsCount(issueCounts.get(IssueStatus.RESOLVED));
    }

    private void populateRecentCashUpdates(DashboardSummaryDto summary) {
        List<CashUpdate> recentUpdates = cashUpdateRepository.findRecentCashUpdates(
                PageRequest.of(0, RECENT_CASH_LIMIT));

        List<DashboardSummaryDto.RecentCashUpdateRow> rows = recentUpdates.stream()
                .map(this::toRecentCashRow)
                .toList();
        summary.setRecentCashUpdates(rows);
    }

    private DashboardSummaryDto.RecentCashUpdateRow toRecentCashRow(CashUpdate update) {
        DashboardSummaryDto.RecentCashUpdateRow row = new DashboardSummaryDto.RecentCashUpdateRow();
        if (update.getAtm() != null) {
            row.setAtmId(update.getAtm().getAtmId());
            row.setAtmCode(update.getAtm().getAtmCode());
            row.setBranchName(update.getAtm().getBranchName());
        }
        row.setTotalEstimatedCash(update.getTotalEstimatedCash());
        row.setFormattedUpdateTime(formatTimestamp(update.getUpdateTime()));
        row.setFreshnessStatus(cashFreshnessService.evaluateFreshness(update));
        row.setUpdatedByName(
                update.getUpdatedBy() != null && update.getUpdatedBy().getFullName() != null
                        ? update.getUpdatedBy().getFullName()
                        : "System"
        );
        return row;
    }

    private void populateSystemAdminMetrics(DashboardSummaryDto summary) {
        long customerCount = userRepository.countByRole(Role.ROLE_CUSTOMER);
        long opsAdminCount = userRepository.countByRole(Role.ROLE_OPS_ADMIN);
        long sysAdminCount = userRepository.countByRole(Role.ROLE_SYS_ADMIN);
        long adminCount = userRepository.countByRoleIn(List.of(Role.ROLE_OPS_ADMIN, Role.ROLE_SYS_ADMIN));

        summary.setTotalUsers(userRepository.count());
        summary.setCustomerAccountsCount(customerCount);
        summary.setOpsAdminCount(opsAdminCount);
        summary.setSysAdminCount(sysAdminCount);
        summary.setAdminAccountsCount(adminCount);

        AuditFilterCriteriaDto auditCriteria = new AuditFilterCriteriaDto();
        auditCriteria.setPage(0);
        auditCriteria.setSize(RECENT_AUDIT_LIMIT);
        summary.setRecentAuditActivities(auditService.searchAuditLogs(auditCriteria).getContent());
    }

    private String formatTimestamp(LocalDateTime timestamp) {
        return timestamp != null ? timestamp.format(DISPLAY_DATE_FORMAT) : "No Update Recorded";
    }

    private long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}
