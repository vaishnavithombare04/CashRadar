package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.dto.DashboardSummaryDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.User;
import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.enums.Role;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.CashUpdateRepository;
import com.smartatm.repository.IssueReportRepository;
import com.smartatm.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

/**
 * Unit tests for {@link DashboardService} verifying live ATM, cash freshness,
 * complaint, user, and recent audit metric calculations.
 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final LocalDateTime FIXED_NOW = LocalDateTime.of(2026, 12, 16, 10, 0, 0);
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW.atZone(ZONE).toInstant(), ZONE);

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private CashUpdateRepository cashUpdateRepository;

    @Mock
    private IssueReportRepository issueReportRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    private CashFreshnessService cashFreshnessService;
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24, FIXED_CLOCK);
        dashboardService = new DashboardService(
                atmRepository,
                cashUpdateRepository,
                issueReportRepository,
                userRepository,
                cashFreshnessService,
                auditService
        );
    }

    @Test
    void buildDashboardSummary_operationsAdmin_computesAtmCashFreshnessAndComplaintMetrics() {
        when(atmRepository.countByActiveTrue()).thenReturn(4L);
        when(atmRepository.countByActiveFalse()).thenReturn(1L);
        when(atmRepository.countActiveAtmsByOperationalStatus()).thenReturn(List.of(
                new Object[] {OperationalStatus.ACTIVE, 2L},
                new Object[] {OperationalStatus.OUT_OF_SERVICE, 1L},
                new Object[] {OperationalStatus.TEMPORARILY_CLOSED, 1L}
        ));

        Atm atm1 = buildAtm(1L, "ATM-PUN-001", "Kothrud Branch");
        Atm atm2 = buildAtm(2L, "ATM-PUN-002", "Shivajinagar Branch");
        Atm atm3 = buildAtm(3L, "ATM-PUN-003", "Baner Branch");
        when(atmRepository.findByActiveTrue()).thenReturn(List.of(atm1, atm2, atm3));

        User admin = new User();
        admin.setFullName("Ops Admin");

        CashUpdate recentUpdate = new CashUpdate();
        recentUpdate.setCashUpdateId(10L);
        recentUpdate.setAtm(atm1);
        recentUpdate.setUpdatedBy(admin);
        recentUpdate.setTotalEstimatedCash(new BigDecimal("180000.00"));
        recentUpdate.setUpdateTime(FIXED_NOW.minusHours(3));

        CashUpdate staleUpdate = new CashUpdate();
        staleUpdate.setCashUpdateId(11L);
        staleUpdate.setAtm(atm2);
        staleUpdate.setUpdatedBy(admin);
        staleUpdate.setTotalEstimatedCash(new BigDecimal("50000.00"));
        staleUpdate.setUpdateTime(FIXED_NOW.minusHours(30));

        when(cashUpdateRepository.findByAtmIdsOrderByUpdateTimeDesc(List.of(1L, 2L, 3L)))
                .thenReturn(List.of(recentUpdate, staleUpdate));
        when(cashUpdateRepository.findRecentCashUpdates(any()))
                .thenReturn(List.of(recentUpdate, staleUpdate));

        when(issueReportRepository.countIssuesByStatus()).thenReturn(List.of(
                new Object[] {IssueStatus.OPEN, 3L},
                new Object[] {IssueStatus.IN_PROGRESS, 2L},
                new Object[] {IssueStatus.RESOLVED, 5L}
        ));

        DashboardSummaryDto summary = dashboardService.buildDashboardSummary(false);

        assertEquals(5L, summary.getTotalAtms());
        assertEquals(4L, summary.getActiveDirectoryAtms());
        assertEquals(1L, summary.getInactiveDirectoryAtms());
        assertEquals(2L, summary.getActiveAtms());
        assertEquals(1L, summary.getOutOfServiceAtms());
        assertEquals(1L, summary.getTemporarilyClosedAtms());
        assertEquals(1L, summary.getStaleCashUpdatesCount());
        assertEquals(1L, summary.getMissingCashUpdatesCount());
        assertEquals(24, summary.getFreshnessHours());
        assertEquals(3L, summary.getOpenComplaintsCount());
        assertEquals(2L, summary.getInProgressComplaintsCount());
        assertEquals(5L, summary.getResolvedComplaintsCount());

        assertEquals(2, summary.getRecentCashUpdates().size());
        DashboardSummaryDto.RecentCashUpdateRow firstRow = summary.getRecentCashUpdates().get(0);
        assertEquals(1L, firstRow.getAtmId());
        assertEquals("ATM-PUN-001", firstRow.getAtmCode());
        assertEquals("Kothrud Branch", firstRow.getBranchName());
        assertEquals(new BigDecimal("180000.00"), firstRow.getTotalEstimatedCash());
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, firstRow.getFreshnessStatus());
        assertEquals("Ops Admin", firstRow.getUpdatedByName());

        verify(userRepository, never()).count();
        verify(auditService, never()).searchAuditLogs(any());
    }

    @Test
    void buildDashboardSummary_systemAdmin_includesUserCountsAndRecentAudits() {
        when(atmRepository.countByActiveTrue()).thenReturn(0L);
        when(atmRepository.countByActiveFalse()).thenReturn(0L);
        when(atmRepository.countActiveAtmsByOperationalStatus()).thenReturn(List.of());
        when(atmRepository.findByActiveTrue()).thenReturn(List.of());
        when(cashUpdateRepository.findRecentCashUpdates(any())).thenReturn(List.of());
        when(issueReportRepository.countIssuesByStatus()).thenReturn(List.of());

        when(userRepository.count()).thenReturn(12L);
        when(userRepository.countByRole(Role.ROLE_CUSTOMER)).thenReturn(9L);
        when(userRepository.countByRole(Role.ROLE_OPS_ADMIN)).thenReturn(2L);
        when(userRepository.countByRole(Role.ROLE_SYS_ADMIN)).thenReturn(1L);
        when(userRepository.countByRoleIn(List.of(Role.ROLE_OPS_ADMIN, Role.ROLE_SYS_ADMIN))).thenReturn(3L);

        AuditLogViewDto auditRow = new AuditLogViewDto();
        auditRow.setAuditId(50L);
        auditRow.setAction(AuditService.ACTION_UPDATE_USER_ROLE);
        auditRow.setEntityType(AuditService.ENTITY_USER);
        when(auditService.searchAuditLogs(any()))
                .thenReturn(new PageImpl<>(List.of(auditRow), PageRequest.of(0, 8), 1));

        DashboardSummaryDto summary = dashboardService.buildDashboardSummary(true);

        assertEquals(12L, summary.getTotalUsers());
        assertEquals(9L, summary.getCustomerAccountsCount());
        assertEquals(3L, summary.getAdminAccountsCount());
        assertEquals(2L, summary.getOpsAdminCount());
        assertEquals(1L, summary.getSysAdminCount());
        assertEquals(1, summary.getRecentAuditActivities().size());
        assertEquals(50L, summary.getRecentAuditActivities().get(0).getAuditId());
        assertTrue(summary.getRecentCashUpdates().isEmpty());
    }

    private Atm buildAtm(Long id, String code, String branch) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(code);
        atm.setBranchName(branch);
        atm.setOperationalStatus(OperationalStatus.ACTIVE);
        atm.setActive(true);
        return atm;
    }
}
