package com.smartatm.dto;

import com.smartatm.enums.IssueStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form-backing DTO for Operations/System Admins updating complaint status and resolution notes.
 */
public class IssueStatusUpdateDto {

    @NotNull(message = "Please select a target status.")
    private IssueStatus status;

    @Size(max = 1000, message = "Resolution notes must not exceed 1000 characters.")
    private String resolutionNotes;

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}
