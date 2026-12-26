package com.sms.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Thread-safe, bounded in-memory login rate limiter with both per-(IP, username)
 * and coarser per-IP counters to deter targeted guessing and username spraying.
 *
 * NOTE: In-memory state is per JVM instance. Move counters to Redis if scaled horizontally.
 */
public class LoginRateLimiter implements AutoCloseable {

    private static final int MAX_IP_FAILS = 30;
    private static final int MAX_ENTRIES = 10_000;

    private static final class Bucket {
        int failures;
        Instant lockedUntil;
        Instant lastSeen;

        Bucket(Instant now) {
            this.lastSeen = now;
        }
    }

    private final int maxAccountFails;
    private final Duration lockDuration;
    private final Clock clock;
    private final ConcurrentHashMap<String, Bucket> accountBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> ipBuckets = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner;

    public LoginRateLimiter(int maxAccountFails, int lockMinutes, Clock clock) {
        this.maxAccountFails = Math.max(1, maxAccountFails);
        this.lockDuration = Duration.ofMinutes(Math.max(1, lockMinutes));
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "sms-rate-limit-cleaner");
            t.setDaemon(true);
            return t;
        });
        this.cleaner.scheduleAtFixedRate(this::evictExpired, 5, 5, TimeUnit.MINUTES);
    }

    /**
     * Returns remaining lock time in seconds when either the (IP, username) or IP bucket
     * is currently locked; returns empty when login attempts are permitted.
     */
    public OptionalLong check(String clientIp, String username) {
        Instant now = clock.instant();
        long accountWait = remainingLockSeconds(accountBuckets.get(accountKey(clientIp, username)), now);
        long ipWait = remainingLockSeconds(ipBuckets.get(ipKey(clientIp)), now);
        long maxWait = Math.max(accountWait, ipWait);
        return maxWait > 0 ? OptionalLong.of(maxWait) : OptionalLong.empty();
    }

    public void recordFailure(String clientIp, String username) {
        Instant now = clock.instant();
        incrementBucket(accountBuckets, accountKey(clientIp, username), maxAccountFails, now);
        incrementBucket(ipBuckets, ipKey(clientIp), MAX_IP_FAILS, now);
    }

    public void recordSuccess(String clientIp, String username) {
        accountBuckets.remove(accountKey(clientIp, username));
    }

    private void incrementBucket(ConcurrentHashMap<String, Bucket> map, String key, int threshold, Instant now) {
        if (map.size() >= MAX_ENTRIES && !map.containsKey(key)) {
            evictExpired();
            if (map.size() >= MAX_ENTRIES) {
                return;
            }
        }
        map.compute(key, (k, existing) -> {
            Bucket bucket = existing == null ? new Bucket(now) : existing;
            if (bucket.lockedUntil != null && !bucket.lockedUntil.isAfter(now)) {
                // Previous lock expired; start a fresh failure window.
                bucket.failures = 0;
                bucket.lockedUntil = null;
            }
            bucket.lastSeen = now;
            bucket.failures++;
            if (bucket.failures >= threshold) {
                bucket.lockedUntil = now.plus(lockDuration);
            }
            return bucket;
        });
    }

    private long remainingLockSeconds(Bucket bucket, Instant now) {
        if (bucket == null || bucket.lockedUntil == null || !bucket.lockedUntil.isAfter(now)) {
            return 0;
        }
        return Math.max(1, Duration.between(now, bucket.lockedUntil).toSeconds());
    }

    private void evictExpired() {
        Instant cutoff = clock.instant().minus(lockDuration.multipliedBy(2));
        evictMap(accountBuckets, cutoff);
        evictMap(ipBuckets, cutoff);
    }

    private void evictMap(ConcurrentHashMap<String, Bucket> map, Instant cutoff) {
        Instant now = clock.instant();
        Iterator<Map.Entry<String, Bucket>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Bucket b = it.next().getValue();
            boolean lockExpired = b.lockedUntil == null || !b.lockedUntil.isAfter(now);
            if (lockExpired && b.lastSeen.isBefore(cutoff)) {
                it.remove();
            }
        }
    }

    private String accountKey(String ip, String username) {
        return ipKey(ip) + ":" + (username == null ? "" : username.trim().toLowerCase(Locale.ROOT));
    }

    private String ipKey(String ip) {
        return ip == null || ip.isBlank() ? "unknown" : ip.trim();
    }

    @Override
    public void close() {
        cleaner.shutdownNow();
    }
}
