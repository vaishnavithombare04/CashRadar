package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.AuditLog;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import com.smartatm.repository.AuditLogRepository;
import com.smartatm.repository.UserRepository;
import com.smartatm.security.CustomUserDetails;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Unit tests for AuditService covering audit log creation, Spring Security actor resolution,
 * unauthenticated/system safety, pagination/filtering, and future Module 5/7 integration hooks.
 */
@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private UserRepository userRepository;

    private AuditService auditService;

    @BeforeEach
    void setUp() {
        auditService = new AuditService(auditLogRepository, userRepository);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void logAction_loggedInCustomUserDetails_resolvesActorAndPersistsAuditLog() {
        User admin = buildUser(7L, "Ops Admin", "ops@cashradar.in", Role.ROLE_OPS_ADMIN);
        CustomUserDetails principal = new CustomUserDetails(admin);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        AuditLog saved = auditService.logAction("create_atm", "atm", 15L, "Created ATM ATM-MUM-001");

        assertEquals(admin, saved.getActorUser());
        assertEquals("CREATE_ATM", saved.getAction());
        assertEquals("ATM", saved.getEntityType());
        assertEquals(15L, saved.getEntityId());
        assertEquals("Created ATM ATM-MUM-001", saved.getDetails());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    void logAction_unauthenticatedOrAnonymous_savesSafelyWithNullActor() {
        AnonymousAuthenticationToken anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        SecurityContextHolder.getContext().setAuthentication(anon);

        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        AuditLog saved = auditService.logSystemAction("SCHEDULER", "SYNC_STATUS", "ATM", 3L, "Nightly check");

        assertNull(saved.getActorUser());
        assertEquals("SYNC_STATUS", saved.getAction());
        assertEquals("ATM", saved.getEntityType());
        assertEquals("[SYSTEM:SCHEDULER] Nightly check", saved.getDetails());
    }

    @Test
    void logAction_explicitActor_usesProvidedUserWithoutSecurityLookup() {
        User sysAdmin = buildUser(1L, "Sys Admin", "sys@cashradar.in", Role.ROLE_SYS_ADMIN);
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        AuditLog saved = auditService.logAction(
                sysAdmin,
                AuditService.ACTION_DEACTIVATE_ATM,
                AuditService.ENTITY_ATM,
                9L,
                "Deactivated ATM ATM-PUN-009"
        );

        assertEquals(sysAdmin, saved.getActorUser());
        assertEquals("DEACTIVATE_ATM", saved.getAction());
        verify(userRepository, never()).findById(any());
        verify(auditLogRepository, never()).delete(any());
    }

    @Test
    void searchAuditLogs_withAllFiltersAndPagination_passesNormalizedCriteriaToRepository() {
        User admin = buildUser(4L, "Priya Sharma", "priya@cashradar.in", Role.ROLE_SYS_ADMIN);
        AuditLog log = new AuditLog();
        log.setAuditId(44L);
        log.setActorUser(admin);
        log.setAction(AuditService.ACTION_DEACTIVATE_ATM);
        log.setEntityType(AuditService.ENTITY_ATM);
        log.setEntityId(12L);
        log.setDetails("Deactivated ATM ATM-PUN-012 (history preserved)");
        log.setCreatedAt(LocalDateTime.of(2026, 12, 15, 10, 30, 0));

        AuditFilterCriteriaDto criteria = new AuditFilterCriteriaDto();
        criteria.setEntityType(" ATM ");
        criteria.setAction(" DEACTIVATE_ATM ");
        criteria.setActorUserId(4L);
        criteria.setActorKeyword(" priya ");
        criteria.setFromDate(LocalDate.of(2026, 12, 1));
        criteria.setToDate(LocalDate.of(2026, 12, 15));
        criteria.setPage(1);
        criteria.setSize(10);

        when(auditLogRepository.searchAuditLogs(
                eq("ATM"),
                eq("DEACTIVATE_ATM"),
                eq(4L),
                eq("priya"),
                eq(LocalDate.of(2026, 12, 1).atStartOfDay()),
                eq(LocalDate.of(2026, 12, 15).atTime(LocalTime.MAX)),
                any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log), PageRequest.of(1, 10), 11));

        Page<AuditLogViewDto> page = auditService.searchAuditLogs(criteria);

        assertEquals(11, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertEquals(1, page.getContent().size());
        AuditLogViewDto row = page.getContent().get(0);
        assertEquals(44L, row.getAuditId());
        assertEquals("Priya Sharma", row.getActorName());
        assertEquals("priya@cashradar.in", row.getActorEmail());
        assertFalse(row.isSystemGenerated());
        assertEquals("DEACTIVATE_ATM", row.getAction());
        assertEquals(12L, row.getEntityId());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(auditLogRepository).searchAuditLogs(
                eq("ATM"), eq("DEACTIVATE_ATM"), eq(4L), eq("priya"),
                any(LocalDateTime.class), any(LocalDateTime.class), pageableCaptor.capture());
        assertEquals(1, pageableCaptor.getValue().getPageNumber());
        assertEquals(10, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void searchAuditLogs_invalidDateRange_throwsIllegalArgumentException() {
        AuditFilterCriteriaDto criteria = new AuditFilterCriteriaDto();
        criteria.setFromDate(LocalDate.of(2026, 12, 20));
        criteria.setToDate(LocalDate.of(2026, 12, 10));

        assertThrows(IllegalArgumentException.class, () -> auditService.searchAuditLogs(criteria));
    }

    @Test
    void historyIntegrationHooks_cashUpdateAndIssueTransition_createExpectedAuditEntries() {
        User opsAdmin = buildUser(2L, "Ops User", "ops@cashradar.in", Role.ROLE_OPS_ADMIN);
        Atm atm = new Atm();
        atm.setAtmId(20L);
        atm.setAtmCode("ATM-MUM-020");

        CashUpdate cashUpdate = new CashUpdate();
        cashUpdate.setCashUpdateId(88L);
        cashUpdate.setAtm(atm);
        cashUpdate.setUpdatedBy(opsAdmin);
        cashUpdate.setTotalEstimatedCash(new BigDecimal("150000.00"));
        cashUpdate.setRemarks("Morning refill");

        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        AuditLog cashAudit = auditService.logCashUpdateRecorded(cashUpdate);
        assertEquals(AuditService.ACTION_RECORD_CASH_UPDATE, cashAudit.getAction());
        assertEquals(AuditService.ENTITY_CASH_UPDATE, cashAudit.getEntityType());
        assertEquals(88L, cashAudit.getEntityId());
        assertTrue(cashAudit.getDetails().contains("ATM-MUM-020"));
        assertTrue(cashAudit.getDetails().contains("150000.00"));

        AuditLog issueAudit = auditService.logIssueStatusTransition(
                55L, "ISS-20261215-0001", "OPEN", "RESOLVED", opsAdmin, "Cash reloaded");
        assertEquals(AuditService.ACTION_UPDATE_ISSUE_STATUS, issueAudit.getAction());
        assertEquals(AuditService.ENTITY_ISSUE_REPORT, issueAudit.getEntityType());
        assertEquals(55L, issueAudit.getEntityId());
        assertTrue(issueAudit.getDetails().contains("OPEN to RESOLVED"));
    }

    private User buildUser(Long id, String name, String email, Role role) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash("encoded");
        user.setRole(role);
        user.setActive(true);
        return user;
    }
}
