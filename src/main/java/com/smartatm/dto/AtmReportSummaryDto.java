package com.smartatm.dto;

import com.smartatm.enums.OperationalStatus;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated ATM directory report DTO covering ATMs by city, area, and operational status.
 */
public class AtmReportSummaryDto {

    private long totalAtms;
    private long activeDirectoryAtms;
    private long inactiveDirectoryAtms;
    private long activeOperationalCount;
    private long outOfServiceCount;
    private long temporarilyClosedCount;
    private long staleOrMissingCashCount;

    private List<CityCountRow> byCity = new ArrayList<>();
    private List<AreaCountRow> byArea = new ArrayList<>();
    private List<StatusCountRow> byOperationalStatus = new ArrayList<>();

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

    public long getActiveOperationalCount() {
        return activeOperationalCount;
    }

    public void setActiveOperationalCount(long activeOperationalCount) {
        this.activeOperationalCount = activeOperationalCount;
    }

    public long getOutOfServiceCount() {
        return outOfServiceCount;
    }

    public void setOutOfServiceCount(long outOfServiceCount) {
        this.outOfServiceCount = outOfServiceCount;
    }

    public long getTemporarilyClosedCount() {
        return temporarilyClosedCount;
    }

    public void setTemporarilyClosedCount(long temporarilyClosedCount) {
        this.temporarilyClosedCount = temporarilyClosedCount;
    }

    public long getStaleOrMissingCashCount() {
        return staleOrMissingCashCount;
    }

    public void setStaleOrMissingCashCount(long staleOrMissingCashCount) {
        this.staleOrMissingCashCount = staleOrMissingCashCount;
    }

    public List<CityCountRow> getByCity() {
        return byCity;
    }

    public void setByCity(List<CityCountRow> byCity) {
        this.byCity = byCity != null ? byCity : new ArrayList<>();
    }

    public List<AreaCountRow> getByArea() {
        return byArea;
    }

    public void setByArea(List<AreaCountRow> byArea) {
        this.byArea = byArea != null ? byArea : new ArrayList<>();
    }

    public List<StatusCountRow> getByOperationalStatus() {
        return byOperationalStatus;
    }

    public void setByOperationalStatus(List<StatusCountRow> byOperationalStatus) {
        this.byOperationalStatus = byOperationalStatus != null ? byOperationalStatus : new ArrayList<>();
    }

    /** Report 1: ATMs grouped by city. */
    public static class CityCountRow {

        private final String city;
        private final long totalCount;
        private final long activeCount;
        private final long inactiveCount;

        public CityCountRow(String city, long totalCount, long activeCount) {
            this.city = city;
            this.totalCount = totalCount;
            this.activeCount = activeCount;
            this.inactiveCount = Math.max(0, totalCount - activeCount);
        }

        public String getCity() {
            return city;
        }

        public long getTotalCount() {
            return totalCount;
        }

        public long getActiveCount() {
            return activeCount;
        }

        public long getInactiveCount() {
            return inactiveCount;
        }
    }

    /** Report 2: ATMs grouped by city and area. */
    public static class AreaCountRow {

        private final String city;
        private final String area;
        private final long totalCount;
        private final long activeCount;

        public AreaCountRow(String city, String area, long totalCount, long activeCount) {
            this.city = city;
            this.area = area;
            this.totalCount = totalCount;
            this.activeCount = activeCount;
        }

        public String getCity() {
            return city;
        }

        public String getArea() {
            return area;
        }

        public long getTotalCount() {
            return totalCount;
        }

        public long getActiveCount() {
            return activeCount;
        }
    }

    /** Report 3: Active ATMs grouped by operational status. */
    public static class StatusCountRow {

        private final OperationalStatus status;
        private final long count;

        public StatusCountRow(OperationalStatus status, long count) {
            this.status = status;
            this.count = count;
        }

        public OperationalStatus getStatus() {
            return status;
        }

        public long getCount() {
            return count;
        }
    }
}
