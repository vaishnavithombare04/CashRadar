package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.smartatm.enums.FreshnessStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link CashFreshnessService} freshness state evaluation.
 */
class CashFreshnessServiceTest {

    private CashFreshnessService cashFreshnessService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24);
    }

    @Test
    void evaluateFreshness_nullUpdateTime_returnsNotAvailable() {
        FreshnessStatus status = cashFreshnessService.evaluateFreshness(null, LocalDateTime.of(2026, 12, 14, 12, 0));
        assertEquals(FreshnessStatus.NOT_AVAILABLE, status);
    }

    @Test
    void evaluateFreshness_withinThreshold_returnsRecentlyUpdated() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 12, 0);
        LocalDateTime twoHoursAgo = now.minusHours(2);

        FreshnessStatus status = cashFreshnessService.evaluateFreshness(twoHoursAgo, now);
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, status);
    }

    @Test
    void evaluateFreshness_olderThanThreshold_returnsOutdated() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 12, 0);
        LocalDateTime thirtyHoursAgo = now.minusHours(30);

        FreshnessStatus status = cashFreshnessService.evaluateFreshness(thirtyHoursAgo, now);
        assertEquals(FreshnessStatus.OUTDATED, status);
    }
}
