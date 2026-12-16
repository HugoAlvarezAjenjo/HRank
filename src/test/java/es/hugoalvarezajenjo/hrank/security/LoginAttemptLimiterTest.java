package es.hugoalvarezajenjo.hrank.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptLimiterTest {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(5);

    private final MutableClock clock = new MutableClock();
    private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock, MAX_FAILURES, WINDOW);

    @Test
    void blocksAfterMaxFailures() {
        failTimes("join:1.2.3.4", MAX_FAILURES - 1);
        assertThat(limiter.isBlocked("join:1.2.3.4")).isFalse();

        limiter.recordFailure("join:1.2.3.4");

        assertThat(limiter.isBlocked("join:1.2.3.4")).isTrue();
    }

    @Test
    void keysAreIndependent() {
        failTimes("join:1.2.3.4", MAX_FAILURES);

        assertThat(limiter.isBlocked("join:5.6.7.8")).isFalse();
    }

    @Test
    void unblocksWhenTheWindowPasses() {
        failTimes("join:1.2.3.4", MAX_FAILURES);

        clock.advance(WINDOW.plusSeconds(1));

        assertThat(limiter.isBlocked("join:1.2.3.4")).isFalse();
    }

    private void failTimes(String key, int times) {
        for (int i = 0; i < times; i++) {
            limiter.recordFailure(key);
        }
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2027-03-01T10:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
