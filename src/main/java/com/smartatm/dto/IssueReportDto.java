package com.smartatm.dto;

import com.smartatm.enums.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form-backing DTO for customer ATM issue submissions.
 */
public class IssueReportDto {

    @NotNull(message = "Please select an ATM.")
    private Long atmId;

    @NotNull(message = "Please select an issue type.")
    private IssueType issueType;

    @NotBlank(message = "Please describe the issue.")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters.")
    private String description;

    public Long getAtmId() {
        return atmId;
    }

    public void setAtmId(Long atmId) {
        this.atmId = atmId;
    }

    public IssueType getIssueType() {
        return issueType;
    }

    public void setIssueType(IssueType issueType) {
        this.issueType = issueType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
