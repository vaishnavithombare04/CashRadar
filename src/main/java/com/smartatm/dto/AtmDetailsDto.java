package com.smartatm.dto;

import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Detailed view DTO for a single ATM, including full address, supported services,
 * latest cash estimate, freshness status, remarks, and denomination breakdown.
 */
public class AtmDetailsDto {

    private Long atmId;
    private String atmCode;
    private String branchName;
    private String addressLine;
    private String area;
    private String city;
    private String state;
    private String pinCode;
    private String contactDetails;
    private OperationalStatus operationalStatus;
    private List<String> supportedServices = new ArrayList<>();
    private BigDecimal estimatedCash;
    private LocalDateTime lastUpdatedTime;
    private String formattedLastUpdated;
    private FreshnessStatus freshnessStatus;
    private String remarks;
    private List<DenominationBreakdownDto> denominationBreakdowns = new ArrayList<>();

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

    public List<String> getSupportedServices() {
        return supportedServices;
    }

    public void setSupportedServices(List<String> supportedServices) {
        this.supportedServices = supportedServices != null ? supportedServices : new ArrayList<>();
    }

    public BigDecimal getEstimatedCash() {
        return estimatedCash;
    }

    public void setEstimatedCash(BigDecimal estimatedCash) {
        this.estimatedCash = estimatedCash;
    }

    public LocalDateTime getLastUpdatedTime() {
        return lastUpdatedTime;
    }

    public void setLastUpdatedTime(LocalDateTime lastUpdatedTime) {
        this.lastUpdatedTime = lastUpdatedTime;
    }

    public String getFormattedLastUpdated() {
        return formattedLastUpdated;
    }

    public void setFormattedLastUpdated(String formattedLastUpdated) {
        this.formattedLastUpdated = formattedLastUpdated;
    }

    public FreshnessStatus getFreshnessStatus() {
        return freshnessStatus;
    }

    public void setFreshnessStatus(FreshnessStatus freshnessStatus) {
        this.freshnessStatus = freshnessStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<DenominationBreakdownDto> getDenominationBreakdowns() {
        return denominationBreakdowns;
    }

    public void setDenominationBreakdowns(List<DenominationBreakdownDto> denominationBreakdowns) {
        this.denominationBreakdowns = denominationBreakdowns != null ? denominationBreakdowns : new ArrayList<>();
    }

    /**
     * Represents note count and estimated subtotal for one currency denomination.
     */
    public static class DenominationBreakdownDto {

        private Integer denominationValue;
        private Integer noteCount;
        private BigDecimal estimatedAmount;

        public DenominationBreakdownDto() {
        }

        public DenominationBreakdownDto(Integer denominationValue, Integer noteCount, BigDecimal estimatedAmount) {
            this.denominationValue = denominationValue;
            this.noteCount = noteCount;
            this.estimatedAmount = estimatedAmount;
        }

        public Integer getDenominationValue() {
            return denominationValue;
        }

        public void setDenominationValue(Integer denominationValue) {
            this.denominationValue = denominationValue;
        }

        public Integer getNoteCount() {
            return noteCount;
        }

        public void setNoteCount(Integer noteCount) {
            this.noteCount = noteCount;
        }

        public BigDecimal getEstimatedAmount() {
            return estimatedAmount;
        }

        public void setEstimatedAmount(BigDecimal estimatedAmount) {
            this.estimatedAmount = estimatedAmount;
        }
    }
}
