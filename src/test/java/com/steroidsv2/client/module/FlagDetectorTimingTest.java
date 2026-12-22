package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FlagDetectorTimingTest {
    @Test
    public void usesMonotonicElapsedTimeWhenWallClockJumps() {
        FakeClock clock = new FakeClock();
        FlagDetectorTiming timing = new FlagDetectorTiming(clock);

        long started = timing.mark();
        clock.wallMillis += 24L * 60L * 60L * 1000L;
        clock.monotonicNanos += 2_500_000_000L;
        assertEquals(2500L, timing.elapsedMillisSince(started));

        clock.wallMillis -= 7L * 24L * 60L * 60L * 1000L;
        clock.monotonicNanos += 100_000_000L;
        assertEquals(2600L, timing.elapsedMillisSince(started));
    }

    @Test
    public void displayWindowExpiresAtSameStrictBoundary() {
        assertFalse(FlagDetectorTiming.isExpired(5000L, 5.0D));
        assertTrue(FlagDetectorTiming.isExpired(5001L, 5.0D));
    }

    @Test
    public void elapsedTimeIsMeasuredFromTheRecordedCorrection() {
        FakeClock clock = new FakeClock();
        FlagDetectorTiming timing = new FlagDetectorTiming(clock);

        long started = timing.mark();
        clock.monotonicNanos += 900_000_000L;

        assertEquals(900L, timing.elapsedMillisSince(started));
    }

    private static final class FakeClock implements FlagDetectorTiming.MonotonicClock {
        private long monotonicNanos = 1_000_000_000L;
        private long wallMillis = 1_700_000_000_000L;

        @Override
        public long nanoTime() {
            return monotonicNanos;
        }
    }
}
