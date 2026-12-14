package com.smartatm.service;

import com.smartatm.enums.FreshnessStatus;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Evaluates cash update freshness against the configurable threshold
 * ({@code smartatm.cash.freshness-hours}).
 */
@Service
public class CashFreshnessService {

    private final int freshnessHours;

    public CashFreshnessService(@Value("${smartatm.cash.freshness-hours:24}") int freshnessHours) {
        this.freshnessHours = freshnessHours > 0 ? freshnessHours : 24;
    }

    /**
     * Evaluates freshness relative to the current system timestamp.
     */
    public FreshnessStatus evaluateFreshness(LocalDateTime updateTime) {
        return evaluateFreshness(updateTime, LocalDateTime.now());
    }

    /**
     * Evaluates freshness relative to an explicit reference timestamp.
     */
    public FreshnessStatus evaluateFreshness(LocalDateTime updateTime, LocalDateTime referenceTime) {
        if (updateTime == null) {
            return FreshnessStatus.NOT_AVAILABLE;
        }
        LocalDateTime cutoff = referenceTime.minusHours(freshnessHours);
        if (updateTime.isBefore(cutoff)) {
            return FreshnessStatus.OUTDATED;
        }
        return FreshnessStatus.RECENTLY_UPDATED;
    }

    public int getFreshnessHours() {
        return freshnessHours;
    }
}
