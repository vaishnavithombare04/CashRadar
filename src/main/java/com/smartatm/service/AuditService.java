package com.smartatm.service;

import com.smartatm.dto.AuditFilterCriteriaDto;
import com.smartatm.dto.AuditLogViewDto;
import com.smartatm.entity.AuditLog;
import com.smartatm.entity.CashUpdate;
import com.smartatm.entity.User;
import com.smartatm.repository.AuditLogRepository;
import com.smartatm.repository.UserRepository;
import com.smartatm.security.CustomUserDetails;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Central service for recording immutable administrative/operational audit logs
 * and retrieving paginated, filtered audit history.
 */
@Service
public class AuditService {

    public static final String ENTITY_ATM = "ATM";
    public static final String ENTITY_CASH_UPDATE = "CASH_UPDATE";
    public static final String ENTITY_ISSUE_REPORT = "ISSUE_REPORT";
    public static final String ENTITY_USER = "USER";

    public static final String ACTION_CREATE_ATM = "CREATE_ATM";
    public static final String ACTION_UPDATE_ATM = "UPDATE_ATM";
    public static final String ACTION_ATM_STATUS_CHANGE = "ATM_STATUS_CHANGE";
    public static final String ACTION_ACTIVATE_ATM = "ACTIVATE_ATM";
    public static final String ACTION_DEACTIVATE_ATM = "DEACTIVATE_ATM";
    public static final String ACTION_RECORD_CASH_UPDATE = "RECORD_CASH_UPDATE";
    public static final String ACTION_UPDATE_ISSUE_STATUS = "UPDATE_ISSUE_STATUS";
    public static final String ACTION_UPDATE_USER_ROLE = "UPDATE_USER_ROLE";

    private static final int MAX_DETAILS_LENGTH = 1000;
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a");

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditService(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    /**
     * Records an audit entry using the currently authenticated Spring Security user
     * (or null when executed in an unauthenticated/system context).
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logAction(String action, String entityType, Long entityId, String details) {
        User actor = resolveCurrentActor();
        return logAction(actor, action, entityType, entityId, details);
    }

    /**
     * Records an audit entry with an explicit actor User (may be null for system-generated actions).
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logAction(User actorUser, String action, String entityType, Long entityId, String details) {
        AuditLog entry = new AuditLog();
        entry.setActorUser(actorUser);
        entry.setAction(normalizeRequired(action, "UNKNOWN_ACTION"));
        entry.setEntityType(normalizeRequired(entityType, "UNKNOWN_ENTITY"));
        entry.setEntityId(entityId);
        entry.setDetails(truncateDetails(details));
        return auditLogRepository.save(entry);
    }

    /**
     * Records a system-generated or unauthenticated action with an explicit source label.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logSystemAction(String systemSource, String action, String entityType, Long entityId, String details) {
        String prefix = (systemSource == null || systemSource.isBlank())
                ? "[SYSTEM] "
                : "[SYSTEM:" + systemSource.trim() + "] ";
        String body = (details == null || details.isBlank()) ? "System action executed." : details.trim();
        return logAction(null, action, entityType, entityId, prefix + body);
    }

    /**
     * Integration point for Module 5 (Cash Availability Management):
     * records an immutable audit trail entry whenever a CashUpdate snapshot is persisted.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logCashUpdateRecorded(CashUpdate cashUpdate) {
        if (cashUpdate == null) {
            throw new IllegalArgumentException("CashUpdate must not be null when recording audit log.");
        }
        Long atmId = cashUpdate.getAtm() != null ? cashUpdate.getAtm().getAtmId() : null;
        String atmCode = cashUpdate.getAtm() != null ? cashUpdate.getAtm().getAtmCode() : "UNKNOWN";
        User actor = cashUpdate.getUpdatedBy() != null ? cashUpdate.getUpdatedBy() : resolveCurrentActor();
        return logCashUpdateRecorded(
                atmId,
                atmCode,
                cashUpdate.getCashUpdateId(),
                cashUpdate.getTotalEstimatedCash(),
                actor,
                cashUpdate.getRemarks()
        );
    }

    /**
     * Integration point for Module 5 when caller passes explicit cash update metadata.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logCashUpdateRecorded(
            Long atmId,
            String atmCode,
            Long cashUpdateId,
            BigDecimal totalEstimatedCash,
            User actor,
            String remarks) {
        StringBuilder sb = new StringBuilder();
        sb.append("Recorded cash update for ATM ").append(atmCode != null ? atmCode : "#" + atmId);
        sb.append(" (atmId=").append(atmId).append(")");
        if (totalEstimatedCash != null) {
            sb.append(", totalEstimatedCash=").append(totalEstimatedCash);
        }
        if (remarks != null && !remarks.isBlank()) {
            sb.append(", remarks='").append(remarks.trim()).append("'");
        }
        User resolvedActor = actor != null ? actor : resolveCurrentActor();
        return logAction(resolvedActor, ACTION_RECORD_CASH_UPDATE, ENTITY_CASH_UPDATE, cashUpdateId, sb.toString());
    }

    /**
     * Integration point for Module 7 (ATM Issue Reporting):
     * records complaint status transitions without introducing a compile dependency on Module 7 classes.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logIssueStatusTransition(
            Long issueId,
            String referenceNumber,
            String oldStatus,
            String newStatus,
            User actor,
            String remarks) {
        StringBuilder sb = new StringBuilder();
        sb.append("Issue ").append(referenceNumber != null ? referenceNumber : "#" + issueId);
        sb.append(" status changed from ").append(oldStatus).append(" to ").append(newStatus);
        if (remarks != null && !remarks.isBlank()) {
            sb.append(". Notes: ").append(remarks.trim());
        }
        User resolvedActor = actor != null ? actor : resolveCurrentActor();
        return logAction(resolvedActor, ACTION_UPDATE_ISSUE_STATUS, ENTITY_ISSUE_REPORT, issueId, sb.toString());
    }

    /**
     * Resolves the current logged-in User from Spring Security's SecurityContextHolder.
     * Returns null safely when unauthenticated or when running as a system process.
     */
    @Transactional(readOnly = true)
    public User resolveCurrentActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails customUser && customUser.getUserId() != null) {
            return userRepository.findById(customUser.getUserId()).orElse(null);
        }

        String username = authentication.getName();
        if (username != null && !username.isBlank() && !"anonymousUser".equalsIgnoreCase(username)) {
            return userRepository.findByEmailIgnoreCase(username.trim()).orElse(null);
        }

        return null;
    }

    /**
     * Retrieves paginated and filtered audit records mapped to view DTOs inside a read-only transaction.
     */
    @Transactional(readOnly = true)
    public Page<AuditLogViewDto> searchAuditLogs(AuditFilterCriteriaDto criteria) {
        AuditFilterCriteriaDto safeCriteria = criteria != null ? criteria : new AuditFilterCriteriaDto();

        if (safeCriteria.getFromDate() != null
                && safeCriteria.getToDate() != null
                && safeCriteria.getFromDate().isAfter(safeCriteria.getToDate())) {
            throw new IllegalArgumentException("From date cannot be after To date.");
        }

        String entityType = trimToNull(safeCriteria.getEntityType());
        String action = trimToNull(safeCriteria.getAction());
        Long actorUserId = safeCriteria.getActorUserId();
        String actorKeyword = trimToNull(safeCriteria.getActorKeyword());
        LocalDateTime startDateTime = safeCriteria.getFromDate() != null
                ? safeCriteria.getFromDate().atStartOfDay()
                : null;
        LocalDateTime endDateTime = safeCriteria.getToDate() != null
                ? safeCriteria.getToDate().atTime(LocalTime.MAX)
                : null;

        int pageIndex = Math.max(0, safeCriteria.getPage());
        int pageSize = (safeCriteria.getSize() < 1 || safeCriteria.getSize() > 100) ? 15 : safeCriteria.getSize();
        Pageable pageable = PageRequest.of(
                pageIndex,
                pageSize,
                Sort.by("createdAt").descending().and(Sort.by("auditId").descending())
        );

        Page<AuditLog> results = auditLogRepository.searchAuditLogs(
                entityType,
                action,
                actorUserId,
                actorKeyword,
                startDateTime,
                endDateTime,
                pageable
        );

        return results.map(this::toViewDto);
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctEntityTypes() {
        return auditLogRepository.findDistinctEntityTypes();
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctActions() {
        return auditLogRepository.findDistinctActions();
    }

    @Transactional(readOnly = true)
    public List<User> getAllActors() {
        return userRepository.findAll(Sort.by("fullName").ascending());
    }

    private AuditLogViewDto toViewDto(AuditLog log) {
        AuditLogViewDto dto = new AuditLogViewDto();
        dto.setAuditId(log.getAuditId());
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setDetails(log.getDetails());
        dto.setCreatedAt(log.getCreatedAt());
        dto.setFormattedCreatedAt(
                log.getCreatedAt() != null ? log.getCreatedAt().format(DISPLAY_DATE_FORMAT) : "-"
        );

        User actor = log.getActorUser();
        if (actor != null) {
            dto.setSystemGenerated(false);
            dto.setActorUserId(actor.getUserId());
            dto.setActorName(actor.getFullName());
            dto.setActorEmail(actor.getEmail());
            dto.setActorRole(actor.getRole() != null ? actor.getRole().getDisplayName() : null);
        } else {
            dto.setSystemGenerated(true);
            dto.setActorName("System / Unauthenticated");
            dto.setActorEmail("SYSTEM");
            dto.setActorRole("System");
        }
        return dto;
    }

    private String normalizeRequired(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncateDetails(String details) {
        if (details == null || details.isBlank()) {
            return "No additional details.";
        }
        String trimmed = details.trim();
        if (trimmed.length() <= MAX_DETAILS_LENGTH) {
            return trimmed;
        }
        return trimmed.substring(0, MAX_DETAILS_LENGTH - 3) + "...";
    }
}
