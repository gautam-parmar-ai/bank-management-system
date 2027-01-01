package com.gautam.bank.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gautam.bank.exception.TooManyLoginAttemptsException;

/**
 * Slows down password guessing: after 5 failed logins, a username has to wait a minute.
 * The wait is short on purpose, so that nobody can lock another user out for long.
 * The counts are kept in memory, so they start again when the application restarts.
 */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(1);

    // Above this size, old entries are removed so that the map can't fill the memory
    private static final int CLEAN_UP_SIZE = 10_000;

    private record Failures(int count, Instant first) {
    }

    private final Map<String, Failures> failuresByUsername = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public void checkAllowed(String username) {

        Failures failures = failuresByUsername.get(key(username));

        if (failures != null && !isOver(failures) && failures.count() >= MAX_FAILURES) {
            throw new TooManyLoginAttemptsException();
        }
    }

    public void recordFailure(String username) {

        if (failuresByUsername.size() > CLEAN_UP_SIZE) {
            failuresByUsername.values().removeIf(this::isOver);
        }

        failuresByUsername.compute(key(username), (name, failures) ->
                failures == null || isOver(failures)
                        ? new Failures(1, clock.instant())
                        : new Failures(failures.count() + 1, failures.first()));
    }

    public void recordSuccess(String username) {
        failuresByUsername.remove(key(username));
    }

    private boolean isOver(Failures failures) {
        return clock.instant().isAfter(failures.first().plus(WINDOW));
    }

    private String key(String username) {
        return username == null ? "" : username.toLowerCase(Locale.ROOT);
    }
}
