package com.steroidsv2.client.module;

import java.util.concurrent.TimeUnit;

/** Monotonic elapsed-time helper for the Flag Detector display window. */
public final class FlagDetectorTiming {
    public interface MonotonicClock {
        long nanoTime();
    }

    private final MonotonicClock clock;

    public FlagDetectorTiming() {
        this(new MonotonicClock() {
            @Override
            public long nanoTime() {
                return System.nanoTime();
            }
        });
    }

    public FlagDetectorTiming(MonotonicClock clock) {
        if (clock == null) throw new IllegalArgumentException("Clock cannot be null");
        this.clock = clock;
    }

    public long mark() {
        return clock.nanoTime();
    }

    public long elapsedMillisSince(long startNanos) {
        long elapsedNanos = clock.nanoTime() - startNanos;
        return elapsedNanos <= 0L ? 0L : TimeUnit.NANOSECONDS.toMillis(elapsedNanos);
    }

    public static boolean isExpired(long elapsedMillis, double displaySeconds) {
        return elapsedMillis > displaySeconds * 1000.0D;
    }
}
