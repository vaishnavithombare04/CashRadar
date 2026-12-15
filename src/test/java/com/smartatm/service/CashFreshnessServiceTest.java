package com.smartatm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.smartatm.entity.CashUpdate;
import com.smartatm.enums.FreshnessStatus;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Deterministic unit tests for {@link CashFreshnessService} covering all freshness states,
 * threshold boundary conditions, configurable hours, and CashUpdate null-vs-zero handling.
 */
class CashFreshnessServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final LocalDateTime FIXED_NOW = LocalDateTime.of(2026, 12, 15, 12, 0, 0);
    private static final Clock FIXED_CLOCK = Clock.fixed(
            FIXED_NOW.atZone(ZONE).toInstant(),
            ZONE
    );

    private CashFreshnessService cashFreshnessService;

    @BeforeEach
    void setUp() {
        cashFreshnessService = new CashFreshnessService(24, FIXED_CLOCK);
    }

    @Test
    void evaluateFreshness_nullUpdateTime_returnsNotAvailable() {
        assertEquals(FreshnessStatus.NOT_AVAILABLE, cashFreshnessService.evaluateFreshness((LocalDateTime) null));
        assertEquals(FreshnessStatus.NOT_AVAILABLE, cashFreshnessService.evaluateFreshness((CashUpdate) null));
    }

    @Test
    void evaluateFreshness_cashUpdateWithNullTimestamp_returnsNotAvailable() {
        CashUpdate updateWithoutTimestamp = new CashUpdate();
        updateWithoutTimestamp.setTotalEstimatedCash(new BigDecimal("1000.00"));
        updateWithoutTimestamp.setUpdateTime(null);

        assertEquals(FreshnessStatus.NOT_AVAILABLE, cashFreshnessService.evaluateFreshness(updateWithoutTimestamp));
    }

    @Test
    void evaluateFreshness_zeroCashWithRecentUpdate_returnsRecentlyUpdatedNotMissing() {
        CashUpdate zeroCashUpdate = new CashUpdate();
        zeroCashUpdate.setTotalEstimatedCash(BigDecimal.ZERO);
        zeroCashUpdate.setUpdateTime(FIXED_NOW.minusHours(1));

        assertEquals(FreshnessStatus.RECENTLY_UPDATED, cashFreshnessService.evaluateFreshness(zeroCashUpdate));
    }

    @Test
    void evaluateFreshness_withinThreshold_returnsRecentlyUpdated() {
        LocalDateTime twoHoursAgo = FIXED_NOW.minusHours(2);

        assertEquals(FreshnessStatus.RECENTLY_UPDATED, cashFreshnessService.evaluateFreshness(twoHoursAgo));
        assertFalse(cashFreshnessService.isOutdated(twoHoursAgo));
    }

    @Test
    void evaluateFreshness_exactThresholdBoundary_returnsRecentlyUpdated() {
        LocalDateTime exactCutoff = FIXED_NOW.minusHours(24);

        assertEquals(exactCutoff, cashFreshnessService.getFreshnessCutoff());
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, cashFreshnessService.evaluateFreshness(exactCutoff));
        assertFalse(cashFreshnessService.isOutdated(exactCutoff));
    }

    @Test
    void evaluateFreshness_oneSecondPastThreshold_returnsOutdated() {
        LocalDateTime justPastCutoff = FIXED_NOW.minusHours(24).minusSeconds(1);

        assertEquals(FreshnessStatus.OUTDATED, cashFreshnessService.evaluateFreshness(justPastCutoff));
        assertTrue(cashFreshnessService.isOutdated(justPastCutoff));
    }

    @Test
    void evaluateFreshness_olderThanThreshold_returnsOutdated() {
        LocalDateTime thirtyHoursAgo = FIXED_NOW.minusHours(30);

        assertEquals(FreshnessStatus.OUTDATED, cashFreshnessService.evaluateFreshness(thirtyHoursAgo));
    }

    @Test
    void constructor_customAndInvalidFreshnessHours_respectsThresholdOrFallsBackTo24() {
        CashFreshnessService sixHourService = new CashFreshnessService(6, Clock.fixed(Instant.parse("2026-12-15T06:30:00Z"), ZONE));
        LocalDateTime ref = LocalDateTime.now(Clock.fixed(Instant.parse("2026-12-15T06:30:00Z"), ZONE));

        assertEquals(6, sixHourService.getFreshnessHours());
        assertEquals(FreshnessStatus.RECENTLY_UPDATED, sixHourService.evaluateFreshness(ref.minusHours(6)));
        assertEquals(FreshnessStatus.OUTDATED, sixHourService.evaluateFreshness(ref.minusHours(6).minusSeconds(1)));

        CashFreshnessService invalidHoursFallback = new CashFreshnessService(0, FIXED_CLOCK);
        assertEquals(24, invalidHoursFallback.getFreshnessHours());
    }
}
