package es.hugoalvarezajenjo.hrank.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;

/**
 * Failed-login limits per client IP. Teams share the venue's IP, and their 16-character codes cannot be guessed,
 * so their limit only stops abuse. Organizer passwords can be guessed, so theirs is strict.
 */
@Component
public class LoginLimits {
    public static final int TEAM_MAX_FAILURES = 30;
    public static final int ORGANIZER_MAX_FAILURES = 5;
    public static final Duration WINDOW = Duration.ofMinutes(5);

    private final LoginAttemptLimiter teams;
    private final LoginAttemptLimiter organizers;

    public LoginLimits(Clock clock) {
        this.teams = new LoginAttemptLimiter(clock, TEAM_MAX_FAILURES, WINDOW);
        this.organizers = new LoginAttemptLimiter(clock, ORGANIZER_MAX_FAILURES, WINDOW);
    }

    public LoginAttemptLimiter teams() {
        return teams;
    }

    public LoginAttemptLimiter organizers() {
        return organizers;
    }
}
