package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.IssueReportDto;
import com.smartatm.dto.IssueStatusUpdateDto;
import com.smartatm.dto.IssueViewDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.IssueHistory;
import com.smartatm.entity.IssueReport;
import com.smartatm.entity.User;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import com.smartatm.enums.Role;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.UnauthorizedIssueAccessException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.IssueHistoryRepository;
import com.smartatm.repository.IssueReportRepository;
import com.smartatm.repository.UserRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link IssueService} covering complaint submission, reference generation,
 * invalid ATM rejection, ownership enforcement, and admin status transitions.
 */
@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock
    private IssueReportRepository issueReportRepository;

    @Mock
    private IssueHistoryRepository issueHistoryRepository;

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    private IssueService issueService;

    @BeforeEach
    void setUp() {
        issueService = new IssueService(
                issueReportRepository,
                issueHistoryRepository,
                atmRepository,
                userRepository,
                auditService);
    }

    @Test
    void submitIssue_validInput_generatesUniqueReferenceAndSavesHistory() {
        Atm atm = buildAtm(1L, "ATM-PUN-001");
        User customer = buildUser(10L, "Asha Customer", "asha@example.com", Role.ROLE_CUSTOMER);

        String todayPrefix = "ISS-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        IssueReport existing = new IssueReport();
        existing.setReferenceNumber(todayPrefix + "0001");

        when(atmRepository.findByAtmIdAndActiveTrue(1L)).thenReturn(Optional.of(atm));
        when(userRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.of(customer));
        when(issueReportRepository.findTopByReferenceNumberStartingWithOrderByReferenceNumberDesc(todayPrefix))
                .thenReturn(Optional.of(existing));
        when(issueReportRepository.existsByReferenceNumber(todayPrefix + "0002")).thenReturn(false);
        when(issueReportRepository.save(any(IssueReport.class))).thenAnswer(inv -> {
            IssueReport r = inv.getArgument(0);
            r.setIssueId(55L);
            return r;
        });
        when(issueHistoryRepository.save(any(IssueHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        IssueReportDto dto = new IssueReportDto();
        dto.setAtmId(1L);
        dto.setIssueType(IssueType.CASH_UNAVAILABLE);
        dto.setDescription("ATM screen shows no cash available for dispensing.");

        IssueViewDto created = issueService.submitIssue(dto, "asha@example.com");

        assertEquals(todayPrefix + "0002", created.getReferenceNumber());
        assertEquals(IssueStatus.OPEN, created.getStatus());
        assertEquals(1, created.getHistory().size());
        verify(issueHistoryRepository).save(any(IssueHistory.class));
        verify(auditService).logAction(
                eq(customer),
                eq(IssueService.ACTION_CREATE_ISSUE_REPORT),
                eq(AuditService.ENTITY_ISSUE_REPORT),
                eq(55L),
                anyString());
    }

    @Test
    void submitIssue_invalidOrInactiveAtm_throwsAtmNotFoundException() {
        when(atmRepository.findByAtmIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        IssueReportDto dto = new IssueReportDto();
        dto.setAtmId(999L);
        dto.setIssueType(IssueType.ATM_OUT_OF_SERVICE);
        dto.setDescription("ATM is completely powered off.");

        assertThrows(AtmNotFoundException.class, () -> issueService.submitIssue(dto, "asha@example.com"));
        verify(issueReportRepository, never()).save(any(IssueReport.class));
    }

    @Test
    void getCustomerIssueDetails_differentCustomer_throwsUnauthorizedException() {
        User owner = buildUser(10L, "Owner Customer", "owner@example.com", Role.ROLE_CUSTOMER);
        IssueReport report = new IssueReport();
        report.setIssueId(7L);
        report.setReferenceNumber("ISS-20261215-0001");
        report.setCustomer(owner);
        report.setAtm(buildAtm(1L, "ATM-PUN-001"));
        report.setIssueType(IssueType.OTHER);
        report.setStatus(IssueStatus.OPEN);

        when(issueReportRepository.findWithDetailsByIssueId(7L)).thenReturn(Optional.of(report));

        assertThrows(
                UnauthorizedIssueAccessException.class,
                () -> issueService.getCustomerIssueDetails(7L, "intruder@example.com"));
    }

    @Test
    void updateIssueStatus_resolvedWithNotes_updatesStatusHistoryAndAuditLog() {
        User owner = buildUser(10L, "Owner Customer", "owner@example.com", Role.ROLE_CUSTOMER);
        User admin = buildUser(20L, "Ops Admin", "ops@example.com", Role.ROLE_OPS_ADMIN);

        IssueReport report = new IssueReport();
        report.setIssueId(12L);
        report.setReferenceNumber("ISS-20261215-0005");
        report.setCustomer(owner);
        report.setAtm(buildAtm(1L, "ATM-PUN-001"));
        report.setIssueType(IssueType.CASH_NOT_DISPENSED);
        report.setStatus(IssueStatus.OPEN);

        when(issueReportRepository.findWithDetailsByIssueId(12L)).thenReturn(Optional.of(report));
        when(userRepository.findByEmailIgnoreCase("ops@example.com")).thenReturn(Optional.of(admin));
        when(issueReportRepository.save(any(IssueReport.class))).thenAnswer(inv -> inv.getArgument(0));
        when(issueHistoryRepository.save(any(IssueHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        when(issueHistoryRepository.findByIssueReportIssueIdOrderByChangedAtAscHistoryIdAsc(12L))
                .thenReturn(List.of(new IssueHistory()));

        IssueStatusUpdateDto updateDto = new IssueStatusUpdateDto();
        updateDto.setStatus(IssueStatus.RESOLVED);
        updateDto.setResolutionNotes("Cash cassette reset and dispenser verified.");

        IssueViewDto updated = issueService.updateIssueStatus(12L, updateDto, "ops@example.com");

        assertEquals(IssueStatus.RESOLVED, updated.getStatus());
        assertEquals("Cash cassette reset and dispenser verified.", updated.getResolutionNotes());
        assertNotNull(report.getResolvedAt());

        ArgumentCaptor<IssueHistory> historyCaptor = ArgumentCaptor.forClass(IssueHistory.class);
        verify(issueHistoryRepository).save(historyCaptor.capture());
        assertEquals(IssueStatus.OPEN, historyCaptor.getValue().getOldStatus());
        assertEquals(IssueStatus.RESOLVED, historyCaptor.getValue().getNewStatus());

        verify(auditService).logIssueStatusTransition(
                eq(12L),
                eq("ISS-20261215-0005"),
                eq("OPEN"),
                eq("RESOLVED"),
                eq(admin),
                eq("Cash cassette reset and dispenser verified."));
    }

    @Test
    void updateIssueStatus_resolvedWithoutNotes_throwsIllegalArgumentException() {
        IssueReport report = new IssueReport();
        report.setIssueId(12L);
        report.setStatus(IssueStatus.OPEN);

        when(issueReportRepository.findWithDetailsByIssueId(12L)).thenReturn(Optional.of(report));

        IssueStatusUpdateDto updateDto = new IssueStatusUpdateDto();
        updateDto.setStatus(IssueStatus.RESOLVED);
        updateDto.setResolutionNotes("   ");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> issueService.updateIssueStatus(12L, updateDto, "ops@example.com"));
        assertTrue(ex.getMessage().contains("Resolution notes"));
        verify(issueReportRepository, never()).save(any(IssueReport.class));
    }

    private Atm buildAtm(Long id, String code) {
        Atm atm = new Atm();
        atm.setAtmId(id);
        atm.setAtmCode(code);
        atm.setBranchName("Kothrud Main Branch");
        atm.setArea("Kothrud");
        atm.setCity("Pune");
        atm.setPinCode("411038");
        atm.setActive(true);
        return atm;
    }

    private User buildUser(Long id, String name, String email, Role role) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setActive(true);
        return user;
    }
}
