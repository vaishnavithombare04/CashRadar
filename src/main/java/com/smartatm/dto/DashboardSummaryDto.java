package com.smartatm.dto;

import com.smartatm.enums.FreshnessStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated live metrics and recent activity lists for Operations Admin
 * and System Admin dashboards.
 */
public class DashboardSummaryDto {

    private long totalAtms;
    private long activeDirectoryAtms;
    private long inactiveDirectoryAtms;
    private long activeAtms;
    private long outOfServiceAtms;
    private long temporarilyClosedAtms;
    private long staleCashUpdatesCount;
    private long missingCashUpdatesCount;
    private int freshnessHours;
    private long openComplaintsCount;
    private long inProgressComplaintsCount;
    private long resolvedComplaintsCount;
    private List<RecentCashUpdateRow> recentCashUpdates = new ArrayList<>();

    private long totalUsers;
    private long customerAccountsCount;
    private long adminAccountsCount;
    private long opsAdminCount;
    private long sysAdminCount;
    private List<AuditLogViewDto> recentAuditActivities = new ArrayList<>();

    public long getTotalAtms() {
        return totalAtms;
    }

    public void setTotalAtms(long totalAtms) {
        this.totalAtms = totalAtms;
    }

    public long getActiveDirectoryAtms() {
        return activeDirectoryAtms;
    }

    public void setActiveDirectoryAtms(long activeDirectoryAtms) {
        this.activeDirectoryAtms = activeDirectoryAtms;
    }

    public long getInactiveDirectoryAtms() {
        return inactiveDirectoryAtms;
    }

    public void setInactiveDirectoryAtms(long inactiveDirectoryAtms) {
        this.inactiveDirectoryAtms = inactiveDirectoryAtms;
    }

    public long getActiveAtms() {
        return activeAtms;
    }

    public void setActiveAtms(long activeAtms) {
        this.activeAtms = activeAtms;
    }

    public long getOutOfServiceAtms() {
        return outOfServiceAtms;
    }

    public void setOutOfServiceAtms(long outOfServiceAtms) {
        this.outOfServiceAtms = outOfServiceAtms;
    }

    public long getTemporarilyClosedAtms() {
        return temporarilyClosedAtms;
    }

    public void setTemporarilyClosedAtms(long temporarilyClosedAtms) {
        this.temporarilyClosedAtms = temporarilyClosedAtms;
    }

    public long getStaleCashUpdatesCount() {
        return staleCashUpdatesCount;
    }

    public void setStaleCashUpdatesCount(long staleCashUpdatesCount) {
        this.staleCashUpdatesCount = staleCashUpdatesCount;
    }

    public long getMissingCashUpdatesCount() {
        return missingCashUpdatesCount;
    }

    public void setMissingCashUpdatesCount(long missingCashUpdatesCount) {
        this.missingCashUpdatesCount = missingCashUpdatesCount;
    }

    public int getFreshnessHours() {
        return freshnessHours;
    }

    public void setFreshnessHours(int freshnessHours) {
        this.freshnessHours = freshnessHours;
    }

    public long getOpenComplaintsCount() {
        return openComplaintsCount;
    }

    public void setOpenComplaintsCount(long openComplaintsCount) {
        this.openComplaintsCount = openComplaintsCount;
    }

    public long getInProgressComplaintsCount() {
        return inProgressComplaintsCount;
    }

    public void setInProgressComplaintsCount(long inProgressComplaintsCount) {
        this.inProgressComplaintsCount = inProgressComplaintsCount;
    }

    public long getResolvedComplaintsCount() {
        return resolvedComplaintsCount;
    }

    public void setResolvedComplaintsCount(long resolvedComplaintsCount) {
        this.resolvedComplaintsCount = resolvedComplaintsCount;
    }

    public List<RecentCashUpdateRow> getRecentCashUpdates() {
        return recentCashUpdates;
    }

    public void setRecentCashUpdates(List<RecentCashUpdateRow> recentCashUpdates) {
        this.recentCashUpdates = recentCashUpdates;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getCustomerAccountsCount() {
        return customerAccountsCount;
    }

    public void setCustomerAccountsCount(long customerAccountsCount) {
        this.customerAccountsCount = customerAccountsCount;
    }

    public long getAdminAccountsCount() {
        return adminAccountsCount;
    }

    public void setAdminAccountsCount(long adminAccountsCount) {
        this.adminAccountsCount = adminAccountsCount;
    }

    public long getOpsAdminCount() {
        return opsAdminCount;
    }

    public void setOpsAdminCount(long opsAdminCount) {
        this.opsAdminCount = opsAdminCount;
    }

    public long getSysAdminCount() {
        return sysAdminCount;
    }

    public void setSysAdminCount(long sysAdminCount) {
        this.sysAdminCount = sysAdminCount;
    }

    public List<AuditLogViewDto> getRecentAuditActivities() {
        return recentAuditActivities;
    }

    public void setRecentAuditActivities(List<AuditLogViewDto> recentAuditActivities) {
        this.recentAuditActivities = recentAuditActivities;
    }

    /**
     * Row projection for the Recent Cash Updates table on the Operations Admin dashboard.
     */
    public static class RecentCashUpdateRow {

        private Long atmId;
        private String atmCode;
        private String branchName;
        private BigDecimal totalEstimatedCash;
        private String formattedUpdateTime;
        private FreshnessStatus freshnessStatus;
        private String updatedByName;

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

        public BigDecimal getTotalEstimatedCash() {
            return totalEstimatedCash;
        }

        public void setTotalEstimatedCash(BigDecimal totalEstimatedCash) {
            this.totalEstimatedCash = totalEstimatedCash;
        }

        public String getFormattedUpdateTime() {
            return formattedUpdateTime;
        }

        public void setFormattedUpdateTime(String formattedUpdateTime) {
            this.formattedUpdateTime = formattedUpdateTime;
        }

        public FreshnessStatus getFreshnessStatus() {
            return freshnessStatus;
        }

        public void setFreshnessStatus(FreshnessStatus freshnessStatus) {
            this.freshnessStatus = freshnessStatus;
        }

        public String getUpdatedByName() {
            return updatedByName;
        }

        public void setUpdatedByName(String updatedByName) {
            this.updatedByName = updatedByName;
        }
    }
}
