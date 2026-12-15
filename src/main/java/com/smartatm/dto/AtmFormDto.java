package com.smartatm.dto;

import com.smartatm.enums.OperationalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Form-backing DTO for creating and editing ATM master records.
 * Enforces server-side Bean Validation so invalid data never reaches the entity layer.
 */
public class AtmFormDto {

    private Long atmId;

    @NotBlank(message = "ATM code is required.")
    @Size(min = 3, max = 30, message = "ATM code must be between 3 and 30 characters.")
    @Pattern(
        regexp = "^[A-Za-z0-9-]+$",
        message = "ATM code may contain only letters, digits, and hyphens (e.g., ATM-MUM-001)."
    )
    private String atmCode;

    @NotBlank(message = "Branch name is required.")
    @Size(max = 120, message = "Branch name must not exceed 120 characters.")
    private String branchName;

    @NotBlank(message = "Address line is required.")
    @Size(max = 255, message = "Address line must not exceed 255 characters.")
    private String addressLine;

    @NotBlank(message = "Area is required.")
    @Size(max = 100, message = "Area must not exceed 100 characters.")
    private String area;

    @NotBlank(message = "City is required.")
    @Size(max = 100, message = "City must not exceed 100 characters.")
    private String city;

    @NotBlank(message = "State is required.")
    @Size(max = 100, message = "State must not exceed 100 characters.")
    private String state;

    @NotBlank(message = "PIN code is required.")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN code must be a valid 6-digit number.")
    private String pinCode;

    @Size(max = 150, message = "Contact details must not exceed 150 characters.")
    private String contactDetails;

    @NotNull(message = "Operational status is required.")
    private OperationalStatus operationalStatus = OperationalStatus.ACTIVE;

    private boolean active = true;

    private List<Long> serviceIds = new ArrayList<>();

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

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }

    public OperationalStatus getOperationalStatus() {
        return operationalStatus;
    }

    public void setOperationalStatus(OperationalStatus operationalStatus) {
        this.operationalStatus = operationalStatus;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Long> getServiceIds() {
        return serviceIds;
    }

    public void setServiceIds(List<Long> serviceIds) {
        this.serviceIds = serviceIds != null ? serviceIds : new ArrayList<>();
    }
}
