package com.smartatm.service;

import com.smartatm.dto.IssueReportDto;
import com.smartatm.dto.IssueStatusUpdateDto;
import com.smartatm.dto.IssueViewDto;
import com.smartatm.entity.Atm;
import com.smartatm.entity.IssueHistory;
import com.smartatm.entity.IssueReport;
import com.smartatm.entity.User;
import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import com.smartatm.exception.AtmNotFoundException;
import com.smartatm.exception.IssueNotFoundException;
import com.smartatm.exception.UnauthorizedIssueAccessException;
import com.smartatm.repository.AtmRepository;
import com.smartatm.repository.IssueHistoryRepository;
import com.smartatm.repository.IssueReportRepository;
import com.smartatm.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for customer ATM complaint submission, ownership-enforced tracking,
 * and administrator status transitions with immutable history and audit logging.
 */
@Service
public class IssueService {

    public static final String ACTION_CREATE_ISSUE_REPORT = "CREATE_ISSUE_REPORT";

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final DateTimeFormatter REF_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    private final IssueReportRepository issueReportRepository;
    private final IssueHistoryRepository issueHistoryRepository;
    private final AtmRepository atmRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public IssueService(
            IssueReportRepository issueReportRepository,
            IssueHistoryRepository issueHistoryRepository,
            AtmRepository atmRepository,
            UserRepository userRepository,
            AuditService auditService) {
        this.issueReportRepository = issueReportRepository;
        this.issueHistoryRepository = issueHistoryRepository;
        this.atmRepository = atmRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    /**
     * Submits a new complaint for an active ATM, generates a unique reference number,
     * records initial OPEN history, and writes an audit trail entry.
     */
    @Transactional
    public IssueViewDto submitIssue(IssueReportDto dto, String customerEmail) {
        if (dto == null || dto.getAtmId() == null) {
            throw new AtmNotFoundException("Selected ATM is invalid.");
        }

        Atm atm = atmRepository.findByAtmIdAndActiveTrue(dto.getAtmId())
                .orElseThrow(() -> new AtmNotFoundException(
                        "Selected ATM was not found or is currently inactive."));

        User customer = resolveUserByEmail(customerEmail);

        IssueReport report = new IssueReport();
        report.setReferenceNumber(generateUniqueReferenceNumber());
        report.setAtm(atm);
        report.setCustomer(customer);
        report.setIssueType(dto.getIssueType());
        report.setDescription(dto.getDescription().trim());
        report.setStatus(IssueStatus.OPEN);

        IssueReport saved = issueReportRepository.save(report);

        IssueHistory initialHistory = new IssueHistory();
        initialHistory.setIssueReport(saved);
        initialHistory.setOldStatus(null);
        initialHistory.setNewStatus(IssueStatus.OPEN);
        initialHistory.setChangedBy(customer);
        initialHistory.setNotes("Complaint submitted by customer.");
        IssueHistory savedHistory = issueHistoryRepository.save(initialHistory);

        auditService.logAction(
                customer,
                ACTION_CREATE_ISSUE_REPORT,
                AuditService.ENTITY_ISSUE_REPORT,
                saved.getIssueId(),
                "Submitted issue " + saved.getReferenceNumber()
                        + " for ATM " + atm.getAtmCode()
                        + " (" + dto.getIssueType().name() + ")");

        return toViewDto(saved, List.of(savedHistory));
    }

    /**
     * Returns only complaints submitted by the authenticated customer.
     */
    @Transactional(readOnly = true)
    public List<IssueViewDto> getCustomerIssues(String customerEmail) {
        User customer = resolveUserByEmail(customerEmail);
        return issueReportRepository
                .findByCustomerUserIdOrderByCreatedAtDescIssueIdDesc(customer.getUserId())
                .stream()
                .map(issue -> toViewDto(issue, Collections.emptyList()))
                .toList();
    }

    /**
     * Loads complaint details and status history for the owning customer.
     * Blocks access if the complaint belongs to another user.
     */
    @Transactional(readOnly = true)
    public IssueViewDto getCustomerIssueDetails(Long issueId, String customerEmail) {
        IssueReport issue = issueReportRepository.findWithDetailsByIssueId(issueId)
                .orElseThrow(() -> new IssueNotFoundException("Complaint #" + issueId + " was not found."));

        if (issue.getCustomer() == null
                || customerEmail == null
                || !issue.getCustomer().getEmail().equalsIgnoreCase(customerEmail.trim())) {
            throw new UnauthorizedIssueAccessException(
                    "You are not authorized to view another customer's complaint.");
        }

        List<IssueHistory> history = issueHistoryRepository
                .findByIssueReportIssueIdOrderByChangedAtAscHistoryIdAsc(issueId);
        return toViewDto(issue, history);
    }

    /**
     * Returns all active ATMs sorted by ATM code for complaint submission dropdowns.
     */
    @Transactional(readOnly = true)
    public List<Atm> getActiveAtmsForSelection() {
        return atmRepository.findByActiveTrue().stream()
                .sorted(Comparator.comparing(Atm::getAtmCode, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Lists complaints for Operations/System Administrators with optional status and type filters.
     */
    @Transactional(readOnly = true)
    public List<IssueViewDto> getAdminIssues(IssueStatus statusFilter, IssueType typeFilter) {
        return issueReportRepository.findFilteredForAdmin(statusFilter, typeFilter).stream()
                .map(issue -> toViewDto(issue, Collections.emptyList()))
                .toList();
    }

    /**
     * Loads full complaint details and transition history for administrators.
     */
    @Transactional(readOnly = true)
    public IssueViewDto getAdminIssueDetails(Long issueId) {
        IssueReport issue = issueReportRepository.findWithDetailsByIssueId(issueId)
                .orElseThrow(() -> new IssueNotFoundException("Complaint #" + issueId + " was not found."));
        List<IssueHistory> history = issueHistoryRepository
                .findByIssueReportIssueIdOrderByChangedAtAscHistoryIdAsc(issueId);
        return toViewDto(issue, history);
    }

    /**
     * Transitions an issue's status, appends resolution notes, records resolvedAt when RESOLVED,
     * inserts an immutable {@link IssueHistory} entry, and logs the transition to {@link AuditService}.
     */
    @Transactional
    public IssueViewDto updateIssueStatus(Long issueId, IssueStatusUpdateDto dto, String adminEmail) {
        if (dto == null || dto.getStatus() == null) {
            throw new IllegalArgumentException("Target status must be provided.");
        }

        IssueReport issue = issueReportRepository.findWithDetailsByIssueId(issueId)
                .orElseThrow(() -> new IssueNotFoundException("Complaint #" + issueId + " was not found."));

        String notes = trimToNull(dto.getResolutionNotes());
        if (dto.getStatus() == IssueStatus.RESOLVED && notes == null) {
            throw new IllegalArgumentException("Resolution notes are required when marking a complaint as Resolved.");
        }

        User adminUser = resolveOptionalUserByEmail(adminEmail);
        IssueStatus oldStatus = issue.getStatus();
        IssueStatus newStatus = dto.getStatus();

        issue.setStatus(newStatus);
        if (notes != null) {
            issue.setResolutionNotes(notes);
        }
        if (newStatus == IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());
        } else {
            issue.setResolvedAt(null);
        }

        IssueReport saved = issueReportRepository.save(issue);

        IssueHistory historyEntry = new IssueHistory();
        historyEntry.setIssueReport(saved);
        historyEntry.setOldStatus(oldStatus);
        historyEntry.setNewStatus(newStatus);
        historyEntry.setChangedBy(adminUser);
        historyEntry.setNotes(notes != null ? notes : "Status updated to " + newStatus.getDisplayName() + ".");
        issueHistoryRepository.save(historyEntry);

        auditService.logIssueStatusTransition(
                saved.getIssueId(),
                saved.getReferenceNumber(),
                oldStatus != null ? oldStatus.name() : "NONE",
                newStatus.name(),
                adminUser,
                notes);

        List<IssueHistory> fullHistory = issueHistoryRepository
                .findByIssueReportIssueIdOrderByChangedAtAscHistoryIdAsc(issueId);
        return toViewDto(saved, fullHistory);
    }

    /**
     * Generates a unique complaint reference in the form {@code ISS-YYYYMMDD-NNNN}.
     */
    String generateUniqueReferenceNumber() {
        String datePart = LocalDate.now().format(REF_DATE_FORMAT);
        String prefix = "ISS-" + datePart + "-";

        int nextSeq = issueReportRepository
                .findTopByReferenceNumberStartingWithOrderByReferenceNumberDesc(prefix)
                .map(IssueReport::getReferenceNumber)
                .map(ref -> parseTrailingSequence(ref, prefix) + 1)
                .orElse(1);

        String candidate = formatReference(prefix, nextSeq);
        while (issueReportRepository.existsByReferenceNumber(candidate)) {
            nextSeq++;
            candidate = formatReference(prefix, nextSeq);
        }
        return candidate;
    }

    private int parseTrailingSequence(String referenceNumber, String prefix) {
        if (referenceNumber == null || !referenceNumber.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(referenceNumber.substring(prefix.length()));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String formatReference(String prefix, int sequence) {
        return prefix + String.format("%04d", sequence);
    }

    private User resolveUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Authenticated user email is required.");
        }
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalStateException("User account not found for email: " + email));
    }

    private User resolveOptionalUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(email.trim()).orElse(null);
    }

    private IssueViewDto toViewDto(IssueReport issue, List<IssueHistory> historyEntries) {
        IssueViewDto dto = new IssueViewDto();
        dto.setIssueId(issue.getIssueId());
        dto.setReferenceNumber(issue.getReferenceNumber());
        dto.setIssueType(issue.getIssueType());
        dto.setStatus(issue.getStatus());
        dto.setDescription(issue.getDescription());
        dto.setResolutionNotes(issue.getResolutionNotes());
        dto.setFormattedCreatedAt(formatTimestamp(issue.getCreatedAt()));
        dto.setFormattedUpdatedAt(formatTimestamp(issue.getUpdatedAt()));
        dto.setFormattedResolvedAt(formatTimestamp(issue.getResolvedAt()));

        if (issue.getAtm() != null) {
            dto.setAtmId(issue.getAtm().getAtmId());
            dto.setAtmCode(issue.getAtm().getAtmCode());
            dto.setBranchName(issue.getAtm().getBranchName());
            dto.setAtmLocation(issue.getAtm().getArea() + ", "
                    + issue.getAtm().getCity() + " - " + issue.getAtm().getPinCode());
        }

        if (issue.getCustomer() != null) {
            dto.setCustomerName(issue.getCustomer().getFullName());
            dto.setCustomerEmail(issue.getCustomer().getEmail());
        }

        if (historyEntries != null && !historyEntries.isEmpty()) {
            List<IssueViewDto.IssueHistoryItemDto> items = historyEntries.stream()
                    .map(h -> {
                        IssueViewDto.IssueHistoryItemDto item = new IssueViewDto.IssueHistoryItemDto();
                        item.setOldStatus(h.getOldStatus());
                        item.setNewStatus(h.getNewStatus());
                        item.setNotes(h.getNotes());
                        item.setFormattedChangedAt(formatTimestamp(h.getChangedAt()));
                        item.setChangedByName(h.getChangedBy() != null
                                ? h.getChangedBy().getFullName()
                                : "System");
                        return item;
                    })
                    .toList();
            dto.setHistory(items);
        }

        return dto;
    }

    private String formatTimestamp(LocalDateTime timestamp) {
        return timestamp != null ? timestamp.format(DISPLAY_DATE_FORMAT) : "-";
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
