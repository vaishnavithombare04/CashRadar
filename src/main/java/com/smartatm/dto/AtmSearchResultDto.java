package com.smartatm.dto;

import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Summary DTO representing an active ATM card in customer search results.
 */
public class AtmSearchResultDto {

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
}
