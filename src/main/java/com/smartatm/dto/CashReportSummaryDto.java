package com.smartatm.dto;

import com.smartatm.enums.FreshnessStatus;
import com.smartatm.enums.OperationalStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated cash report DTO covering outdated/missing cash updates,
 * latest cash estimates per ATM, and denomination-wise cash totals.
 */
public class CashReportSummaryDto {

    private int freshnessHours;
    private long totalActiveAtms;
    private long recentlyUpdatedCount;
    private long outdatedCount;
    private long missingUpdateCount;
    private BigDecimal totalEstimatedCashAcrossAtms = BigDecimal.ZERO;

    private List<AtmCashSummaryRow> staleOrMissingAtms = new ArrayList<>();
    private List<AtmCashSummaryRow> cashByAtm = new ArrayList<>();
    private List<DenominationTotalRow> cashByDenomination = new ArrayList<>();

    public int getFreshnessHours() {
        return freshnessHours;
    }

    public void setFreshnessHours(int freshnessHours) {
        this.freshnessHours = freshnessHours;
    }

    public long getTotalActiveAtms() {
        return totalActiveAtms;
    }

    public void setTotalActiveAtms(long totalActiveAtms) {
        this.totalActiveAtms = totalActiveAtms;
    }

    public long getRecentlyUpdatedCount() {
        return recentlyUpdatedCount;
    }

    public void setRecentlyUpdatedCount(long recentlyUpdatedCount) {
        this.recentlyUpdatedCount = recentlyUpdatedCount;
    }

    public long getOutdatedCount() {
        return outdatedCount;
    }

    public void setOutdatedCount(long outdatedCount) {
        this.outdatedCount = outdatedCount;
    }

    public long getMissingUpdateCount() {
        return missingUpdateCount;
    }

    public void setMissingUpdateCount(long missingUpdateCount) {
        this.missingUpdateCount = missingUpdateCount;
    }

    public BigDecimal getTotalEstimatedCashAcrossAtms() {
        return totalEstimatedCashAcrossAtms;
    }

    public void setTotalEstimatedCashAcrossAtms(BigDecimal totalEstimatedCashAcrossAtms) {
        this.totalEstimatedCashAcrossAtms = totalEstimatedCashAcrossAtms != null
                ? totalEstimatedCashAcrossAtms
                : BigDecimal.ZERO;
    }

    public List<AtmCashSummaryRow> getStaleOrMissingAtms() {
        return staleOrMissingAtms;
    }

    public void setStaleOrMissingAtms(List<AtmCashSummaryRow> staleOrMissingAtms) {
        this.staleOrMissingAtms = staleOrMissingAtms != null ? staleOrMissingAtms : new ArrayList<>();
    }

    public List<AtmCashSummaryRow> getCashByAtm() {
        return cashByAtm;
    }

    public void setCashByAtm(List<AtmCashSummaryRow> cashByAtm) {
        this.cashByAtm = cashByAtm != null ? cashByAtm : new ArrayList<>();
    }

    public List<DenominationTotalRow> getCashByDenomination() {
        return cashByDenomination;
    }

    public void setCashByDenomination(List<DenominationTotalRow> cashByDenomination) {
        this.cashByDenomination = cashByDenomination != null ? cashByDenomination : new ArrayList<>();
    }

    /** Reports 4 & 5: Per-ATM cash availability and freshness row. */
    public static class AtmCashSummaryRow {

        private Long atmId;
        private String atmCode;
        private String branchName;
        private String city;
        private String area;
        private OperationalStatus operationalStatus;
        private BigDecimal estimatedCash;
        private String formattedLastUpdated;
        private FreshnessStatus freshnessStatus;
        private String remarks;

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

        public OperationalStatus getOperationalStatus() {
            return operationalStatus;
        }

        public void setOperationalStatus(OperationalStatus operationalStatus) {
            this.operationalStatus = operationalStatus;
        }

        public BigDecimal getEstimatedCash() {
            return estimatedCash;
        }

        public void setEstimatedCash(BigDecimal estimatedCash) {
            this.estimatedCash = estimatedCash;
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
    }

    /** Report 6: Latest estimated cash aggregated by currency denomination. */
    public static class DenominationTotalRow {

        private final Integer denominationValue;
        private final long totalNoteCount;
        private final BigDecimal totalEstimatedAmount;

        public DenominationTotalRow(
                Integer denominationValue,
                long totalNoteCount,
                BigDecimal totalEstimatedAmount) {
            this.denominationValue = denominationValue;
            this.totalNoteCount = totalNoteCount;
            this.totalEstimatedAmount = totalEstimatedAmount != null ? totalEstimatedAmount : BigDecimal.ZERO;
        }

        public Integer getDenominationValue() {
            return denominationValue;
        }

        public long getTotalNoteCount() {
            return totalNoteCount;
        }

        public BigDecimal getTotalEstimatedAmount() {
            return totalEstimatedAmount;
        }
    }
}
