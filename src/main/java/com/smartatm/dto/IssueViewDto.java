package com.smartatm.dto;

import com.smartatm.enums.IssueStatus;
import com.smartatm.enums.IssueType;
import java.util.ArrayList;
import java.util.List;

/**
 * Detached view DTO representing a customer complaint and its status transition history.
 */
public class IssueViewDto {

    private Long issueId;
    private String referenceNumber;
    private Long atmId;
    private String atmCode;
    private String branchName;
    private String atmLocation;
    private String customerName;
    private String customerEmail;
    private IssueType issueType;
    private IssueStatus status;
    private String description;
    private String resolutionNotes;
    private String formattedCreatedAt;
    private String formattedUpdatedAt;
    private String formattedResolvedAt;
    private List<IssueHistoryItemDto> history = new ArrayList<>();

    public Long getIssueId() {
        return issueId;
    }

    public void setIssueId(Long issueId) {
        this.issueId = issueId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public Long getAtmId() {
        return atmId;
    }

    public void setAtmId(Long atmId) {
        this.atmId = atmId;
    }

    public String getAtmCode() {
        return atmCode;
    }

    public void setAtmCode(String atmCode) {
        this.atmCode = atmCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getAtmLocation() {
        return atmLocation;
    }

    public void setAtmLocation(String atmLocation) {
        this.atmLocation = atmLocation;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public IssueType getIssueType() {
        return issueType;
    }

    public void setIssueType(IssueType issueType) {
        this.issueType = issueType;
    }

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getFormattedCreatedAt() {
        return formattedCreatedAt;
    }

    public void setFormattedCreatedAt(String formattedCreatedAt) {
        this.formattedCreatedAt = formattedCreatedAt;
    }

    public String getFormattedUpdatedAt() {
        return formattedUpdatedAt;
    }

    public void setFormattedUpdatedAt(String formattedUpdatedAt) {
        this.formattedUpdatedAt = formattedUpdatedAt;
    }

    public String getFormattedResolvedAt() {
        return formattedResolvedAt;
    }

    public void setFormattedResolvedAt(String formattedResolvedAt) {
        this.formattedResolvedAt = formattedResolvedAt;
    }

    public List<IssueHistoryItemDto> getHistory() {
        return history;
    }

    public void setHistory(List<IssueHistoryItemDto> history) {
        this.history = history != null ? history : new ArrayList<>();
    }

    /**
     * Single status change event inside {@link IssueViewDto}.
     */
    public static class IssueHistoryItemDto {

        private IssueStatus oldStatus;
        private IssueStatus newStatus;
        private String changedByName;
        private String notes;
        private String formattedChangedAt;

        public IssueStatus getOldStatus() {
            return oldStatus;
        }

        public void setOldStatus(IssueStatus oldStatus) {
            this.oldStatus = oldStatus;
        }

        public IssueStatus getNewStatus() {
            return newStatus;
        }

        public void setNewStatus(IssueStatus newStatus) {
            this.newStatus = newStatus;
        }

        public String getChangedByName() {
            return changedByName;
        }

        public void setChangedByName(String changedByName) {
            this.changedByName = changedByName;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public String getFormattedChangedAt() {
            return formattedChangedAt;
        }

        public void setFormattedChangedAt(String formattedChangedAt) {
            this.formattedChangedAt = formattedChangedAt;
        }
    }
}
