package com.sms.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Bounded per-IP fixed-window rate limiter for public self-registration
 * (default: 10 registrations per hour per IP).
 */
public class RegistrationRateLimiter implements AutoCloseable {

    private static final int MAX_ENTRIES = 10_000;

    private static final class Window {
        int count;
        Instant windowStart;

        Window(Instant start) {
            this.windowStart = start;
        }
    }

    private final int maxRequests;
    private final Duration windowDuration;
    private final Clock clock;
    private final ConcurrentHashMap<String, Window> buckets = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner;

    public RegistrationRateLimiter(int maxRequests, Duration windowDuration, Clock clock) {
        this.maxRequests = Math.max(1, maxRequests);
        this.windowDuration = Objects.requireNonNull(windowDuration, "windowDuration must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "sms-register-limit-cleaner");
            t.setDaemon(true);
            return t;
        });
        this.cleaner.scheduleAtFixedRate(this::evictExpired, 15, 15, TimeUnit.MINUTES);
    }

    /**
     * Records an attempt if permitted; returns remaining wait seconds when over the limit.
     */
    public OptionalLong tryAcquire(String clientIp) {
        String key = (clientIp == null || clientIp.isBlank()) ? "unknown" : clientIp.trim();
        Instant now = clock.instant();
        if (buckets.size() >= MAX_ENTRIES && !buckets.containsKey(key)) {
            evictExpired();
            if (buckets.size() >= MAX_ENTRIES) {
                return OptionalLong.of(windowDuration.toSeconds());
            }
        }
        long[] waitRef = new long[] { 0 };
        buckets.compute(key, (k, existing) -> {
            Window w = existing;
            if (w == null || !w.windowStart.plus(windowDuration).isAfter(now)) {
                w = new Window(now);
            }
            if (w.count >= maxRequests) {
                waitRef[0] = Math.max(1, Duration.between(now, w.windowStart.plus(windowDuration)).toSeconds());
                return w;
            }
            w.count++;
            return w;
        });
        return waitRef[0] > 0 ? OptionalLong.of(waitRef[0]) : OptionalLong.empty();
    }

    private void evictExpired() {
        Instant now = clock.instant();
        Iterator<Map.Entry<String, Window>> it = buckets.entrySet().iterator();
        while (it.hasNext()) {
            Window w = it.next().getValue();
            if (!w.windowStart.plus(windowDuration).isAfter(now)) {
                it.remove();
            }
        }
    }

    @Override
    public void close() {
        cleaner.shutdownNow();
    }
}
