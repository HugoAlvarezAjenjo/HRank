package es.hugoalvarezajenjo.hrank.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory failed-login counter per key (e.g. client IP). Resets on restart, which is fine for its purpose. */
public class LoginAttemptLimiter {
    private static final int PRUNE_THRESHOLD = 10_000;

    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();
    private final Clock clock;
    private final int maxFailures;
    private final Duration window;

    public LoginAttemptLimiter(Clock clock, int maxFailures, Duration window) {
        this.clock = clock;
        this.maxFailures = maxFailures;
        this.window = window;
    }

    public boolean isBlocked(String key) {
        Deque<Instant> attempts = failures.get(key);
        if (attempts == null) {
            return false;
        }
        synchronized (attempts) {
            dropExpired(attempts);
            return attempts.size() >= maxFailures;
        }
    }

    public void recordFailure(String key) {
        if (failures.size() > PRUNE_THRESHOLD) {
            prune();
        }
        Deque<Instant> attempts = failures.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (attempts) {
            dropExpired(attempts);
            attempts.addLast(clock.instant());
        }
    }

    private void prune() {
        failures.values().removeIf(attempts -> {
            synchronized (attempts) {
                dropExpired(attempts);
                return attempts.isEmpty();
            }
        });
    }

    private void dropExpired(Deque<Instant> attempts) {
        Instant cutoff = clock.instant().minus(window);
        while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) {
            attempts.removeFirst();
        }
    }
}
