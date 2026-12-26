package com.sms.exception;

public class LockedException extends RuntimeException {

    private final long retryAfterSeconds;

    public LockedException(String message, long retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = Math.max(1, retryAfterSeconds);
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
