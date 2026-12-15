package com.smartatm.service;

import com.smartatm.entity.CashUpdate;
import com.smartatm.enums.FreshnessStatus;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Evaluates cash update freshness against the configurable threshold
 * ({@code smartatm.cash.freshness-hours}, default 24 hours).
 * Supports deterministic {@link Clock} injection for unit testing.
 */
@Service
public class CashFreshnessService {

    private static final int DEFAULT_FRESHNESS_HOURS = 24;

    private final int freshnessHours;
    private final Clock clock;

    @Autowired
    public CashFreshnessService(@Value("${smartatm.cash.freshness-hours:24}") int freshnessHours) {
        this(freshnessHours, Clock.systemDefaultZone());
    }

    public CashFreshnessService(int freshnessHours, Clock clock) {
        this.freshnessHours = freshnessHours > 0 ? freshnessHours : DEFAULT_FRESHNESS_HOURS;
        this.clock = Objects.requireNonNullElse(clock, Clock.systemDefaultZone());
    }

    /**
     * Evaluates freshness of a {@link CashUpdate} snapshot using the configured Clock.
     * A missing update (null or null updateTime) always yields {@link FreshnessStatus#NOT_AVAILABLE}.
     */
    public FreshnessStatus evaluateFreshness(CashUpdate latestUpdate) {
        if (latestUpdate == null || latestUpdate.getUpdateTime() == null) {
            return FreshnessStatus.NOT_AVAILABLE;
        }
        return evaluateFreshness(latestUpdate.getUpdateTime());
    }

    /**
     * Evaluates freshness relative to the service's configured {@link Clock}.
     */
    public FreshnessStatus evaluateFreshness(LocalDateTime updateTime) {
        return evaluateFreshness(updateTime, LocalDateTime.now(clock));
    }

    /**
     * Evaluates freshness relative to an explicit reference timestamp.
     * Updates at or after {@code referenceTime.minusHours(freshnessHours)} are {@link FreshnessStatus#RECENTLY_UPDATED}.
     */
    public FreshnessStatus evaluateFreshness(LocalDateTime updateTime, LocalDateTime referenceTime) {
        if (updateTime == null) {
            return FreshnessStatus.NOT_AVAILABLE;
        }
        LocalDateTime safeReference = referenceTime != null ? referenceTime : LocalDateTime.now(clock);
        LocalDateTime cutoff = safeReference.minusHours(freshnessHours);
        if (updateTime.isBefore(cutoff)) {
            return FreshnessStatus.OUTDATED;
        }
        return FreshnessStatus.RECENTLY_UPDATED;
    }

    /**
     * Returns true when a cash update timestamp exists and is strictly older than the freshness threshold.
     */
    public boolean isOutdated(LocalDateTime updateTime) {
        return evaluateFreshness(updateTime) == FreshnessStatus.OUTDATED;
    }

    /**
     * Returns the cutoff timestamp (now - freshnessHours) using the configured {@link Clock}.
     */
    public LocalDateTime getFreshnessCutoff() {
        return LocalDateTime.now(clock).minusHours(freshnessHours);
    }

    public int getFreshnessHours() {
        return freshnessHours;
    }
}
