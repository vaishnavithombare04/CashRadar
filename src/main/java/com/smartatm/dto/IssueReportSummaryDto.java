package com.smartatm.dto;

import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated complaint & administrative activity report DTO covering
 * complaints by type, complaints by status, and audit log action summaries.
 */
public class IssueReportSummaryDto {

    private long totalComplaints;
    private long openCount;
    private long inProgressCount;
    private long resolvedCount;
    private long totalAuditEvents;

    private List<TypeCountRow> byType = new ArrayList<>();
    private List<StatusCountRow> byStatus = new ArrayList<>();
    private List<AuditActivityRow> auditActivities = new ArrayList<>();

    public long getTotalComplaints() {
        return totalComplaints;
    }

    public void setTotalComplaints(long totalComplaints) {
        this.totalComplaints = totalComplaints;
    }

    public long getOpenCount() {
        return openCount;
    }

    public void setOpenCount(long openCount) {
        this.openCount = openCount;
    }

    public long getInProgressCount() {
        return inProgressCount;
    }

    public void setInProgressCount(long inProgressCount) {
        this.inProgressCount = inProgressCount;
    }

    public long getResolvedCount() {
        return resolvedCount;
    }

    public void setResolvedCount(long resolvedCount) {
        this.resolvedCount = resolvedCount;
    }

    public long getTotalAuditEvents() {
        return totalAuditEvents;
    }

    public void setTotalAuditEvents(long totalAuditEvents) {
        this.totalAuditEvents = totalAuditEvents;
    }

    public List<TypeCountRow> getByType() {
        return byType;
    }

    public void setByType(List<TypeCountRow> byType) {
        this.byType = byType != null ? byType : new ArrayList<>();
    }

    public List<StatusCountRow> getByStatus() {
        return byStatus;
    }

    public void setByStatus(List<StatusCountRow> byStatus) {
        this.byStatus = byStatus != null ? byStatus : new ArrayList<>();
    }

    public List<AuditActivityRow> getAuditActivities() {
        return auditActivities;
    }

    public void setAuditActivities(List<AuditActivityRow> auditActivities) {
        this.auditActivities = auditActivities != null ? auditActivities : new ArrayList<>();
    }

    /** Report 7: Complaints grouped by issue type. */
    public static class TypeCountRow {

        private final IssueType issueType;
        private final long count;

        public TypeCountRow(IssueType issueType, long count) {
            this.issueType = issueType;
            this.count = count;
        }

        public IssueType getIssueType() {
            return issueType;
        }

        public long getCount() {
            return count;
        }
    }

    /** Report 8: Complaints grouped by status. */
    public static class StatusCountRow {

        private final IssueStatus status;
        private final long count;

        public StatusCountRow(IssueStatus status, long count) {
            this.status = status;
            this.count = count;
        }

        public IssueStatus getStatus() {
            return status;
        }

        public long getCount() {
            return count;
        }
    }

    /** Report 9: Administrative activities summary grouped by entity type and action. */
    public static class AuditActivityRow {

        private final String entityType;
        private final String action;
        private final long eventCount;
        private final String formattedLastOccurredAt;

        public AuditActivityRow(
                String entityType,
                String action,
                long eventCount,
                String formattedLastOccurredAt) {
            this.entityType = entityType;
            this.action = action;
            this.eventCount = eventCount;
            this.formattedLastOccurredAt = formattedLastOccurredAt;
        }

        public String getEntityType() {
            return entityType;
        }

        public String getAction() {
            return action;
        }

        public long getEventCount() {
            return eventCount;
        }

        public String getFormattedLastOccurredAt() {
            return formattedLastOccurredAt;
        }
    }
}
