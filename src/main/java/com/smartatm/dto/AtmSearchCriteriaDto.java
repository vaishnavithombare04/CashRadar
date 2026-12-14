package com.smartatm.dto;

import com.smartatm.enums.OperationalStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Form and query criteria DTO for searching and filtering active ATMs.
 * Defaults operationalStatus to ACTIVE for standard customer searches.
 */
public class AtmSearchCriteriaDto {

    @Size(max = 100, message = "City must not exceed 100 characters.")
    private String city;

    @Size(max = 100, message = "Area must not exceed 100 characters.")
    private String area;

    @Pattern(regexp = "^(\\d{3,6})?$", message = "PIN code must be 3 to 6 digits.")
    private String pinCode;

    private OperationalStatus operationalStatus = OperationalStatus.ACTIVE;

    private List<Long> serviceIds = new ArrayList<>();

    @Min(value = 0, message = "Page number cannot be negative.")
    private int page = 0;

    @Min(value = 1, message = "Page size must be at least 1.")
    @Max(value = 50, message = "Page size cannot exceed 50.")
    private int size = 6;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public OperationalStatus getOperationalStatus() {
        return operationalStatus;
    }

    public void setOperationalStatus(OperationalStatus operationalStatus) {
        this.operationalStatus = operationalStatus;
    }

    public List<Long> getServiceIds() {
        return serviceIds;
    }

    public void setServiceIds(List<Long> serviceIds) {
        this.serviceIds = serviceIds != null ? serviceIds : new ArrayList<>();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
