package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link ReportService} covering all 9 required administrative reports.
 */
@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private CashUpdateRepository cashUpdateRepository;

    @Mock
    private IssueReportRepository issueReportRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    private CashFreshnessService cashFreshnessService;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24);
        reportService = new ReportService(
                atmRepository,
                cashUpdateRepository,
                issueReportRepository,
                auditLogRepository,
                cashFreshnessService);
    }

    @Test
    void generateAtmReport_aggregatesCityAreaOperationalStatusAndStaleCount() {
        when(atmRepository.countByActiveTrue()).thenReturn(4L);
        when(atmRepository.countByActiveFalse()).thenReturn(1L);
        when(atmRepository.countAtmsByCity()).thenReturn(List.of(
                new Object[]{"Pune", 4L, 3L},
                new Object[]{"Mumbai", 1L, 1L}));
        when(atmRepository.countAtmsByArea()).thenReturn(List.<Object[]>of(
                new Object[]{"Pune", "Kothrud", 2L, 2L}));
        when(atmRepository.countActiveAtmsByOperationalStatus()).thenReturn(List.of(
                new Object[]{OperationalStatus.ACTIVE, 3L},
                new Object[]{OperationalStatus.OUT_OF_SERVICE, 1L}));

        Atm staleAtm = buildAtm(1L, "ATM-PUN-001");
        when(atmRepository.findByActiveTrue()).thenReturn(List.of(staleAtm));
        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(1L))).thenReturn(List.of());

        AtmReportSummaryDto report = reportService.generateAtmReport();

        assertEquals(5L, report.getTotalAtms());
        assertEquals(4L, report.getActiveDirectoryAtms());
        assertEquals(1L, report.getInactiveDirectoryAtms());
        assertEquals(3L, report.getActiveOperationalCount());
        assertEquals(1L, report.getOutOfServiceCount());
        assertEquals(0L, report.getTemporarilyClosedCount());
        assertEquals(1L, report.getStaleOrMissingCashCount());
        assertEquals(2, report.getByCity().size());
        assertEquals(1, report.getByArea().size());
    }

    @Test
    void generateCashReport_evaluatesFreshnessTotalsAndDenominations() {
        Atm freshAtm = buildAtm(1L, "ATM-PUN-001");
        Atm outdatedAtm = buildAtm(2L, "ATM-PUN-002");
        Atm missingAtm = buildAtm(3L, "ATM-PUN-003");

        CashUpdate freshUpdate = new CashUpdate();
        freshUpdate.setCashUpdateId(101L);
        freshUpdate.setAtm(freshAtm);
        freshUpdate.setTotalEstimatedCash(new BigDecimal("300000.00"));
        freshUpdate.setUpdateTime(LocalDateTime.now().minusHours(2));

        CashUpdate oldUpdate = new CashUpdate();
        oldUpdate.setCashUpdateId(102L);
        oldUpdate.setAtm(outdatedAtm);
        oldUpdate.setTotalEstimatedCash(new BigDecimal("50000.00"));
        oldUpdate.setUpdateTime(LocalDateTime.now().minusHours(40));

        when(atmRepository.findByActiveTrue()).thenReturn(List.of(freshAtm, outdatedAtm, missingAtm));
        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(1L, 2L, 3L)))
                .thenReturn(List.of(freshUpdate, oldUpdate));
        when(cashUpdateRepository.sumDenominationBreakdownForUpdates(List.of(101L, 102L)))
                .thenReturn(List.of(
                        new Object[]{500, 600L, new BigDecimal("300000.00")},
                        new Object[]{200, 250L, new BigDecimal("50000.00")}));

        CashReportSummaryDto report = reportService.generateCashReport();

        assertEquals(3L, report.getTotalActiveAtms());
        assertEquals(1L, report.getRecentlyUpdatedCount());
        assertEquals(1L, report.getOutdatedCount());
        assertEquals(1L, report.getMissingUpdateCount());
        assertEquals(new BigDecimal("350000.00"), report.getTotalEstimatedCashAcrossAtms());
        assertEquals(2, report.getStaleOrMissingAtms().size());
        assertEquals(2, report.getCashByDenomination().size());

        CashReportSummaryDto.AtmCashSummaryRow missingRow = report.getCashByAtm().stream()
                .filter(r -> "ATM-PUN-003".equals(r.getAtmCode()))
                .findFirst()
                .orElseThrow();
        assertNull(missingRow.getEstimatedCash());
        assertEquals(FreshnessStatus.NOT_AVAILABLE, missingRow.getFreshnessStatus());
    }

    @Test
    void generateIssueAndAuditReport_aggregatesComplaintsAndAuditSummary() {
        when(issueReportRepository.countIssuesByType()).thenReturn(List.of(
                new Object[]{IssueType.CASH_UNAVAILABLE, 4L},
                new Object[]{IssueType.ATM_OUT_OF_SERVICE, 2L}));
        when(issueReportRepository.countIssuesByStatus()).thenReturn(List.of(
                new Object[]{IssueStatus.OPEN, 3L},
                new Object[]{IssueStatus.IN_PROGRESS, 1L},
                new Object[]{IssueStatus.RESOLVED, 2L}));
        when(auditLogRepository.summarizeAuditActivities()).thenReturn(List.<Object[]>of(
                new Object[]{"ATM", "CREATE_ATM", 5L, LocalDateTime.of(2026, 12, 15, 11, 30)},
                new Object[]{"ISSUE_REPORT", "UPDATE_ISSUE_STATUS", 3L, LocalDateTime.of(2026, 12, 15, 14, 0)}));

        IssueReportSummaryDto report = reportService.generateIssueAndAuditReport();

        assertEquals(6L, report.getTotalComplaints());
        assertEquals(3L, report.getOpenCount());
        assertEquals(1L, report.getInProgressCount());
        assertEquals(2L, report.getResolvedCount());
        assertEquals(IssueType.values().length, report.getByType().size());
        assertEquals(IssueStatus.values().length, report.getByStatus().size());
        assertEquals(8L, report.getTotalAuditEvents());
        assertEquals(2, report.getAuditActivities().size());
    }

    private Atm buildAtm(Long id, String code) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(code);
        atm.setBranchName("Branch " + code);
        atm.setCity("Pune");
        atm.setArea("Kothrud");
        atm.setOperationalStatus(OperationalStatus.ACTIVE);
        atm.setActive(true);
        return atm;
    }
}
