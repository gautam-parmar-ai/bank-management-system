package com.gautam.bank.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gautam.bank.exception.TooManyLoginAttemptsException;

class LoginAttemptServiceTest {

    private static final Instant START = Instant.parse("2027-01-01T12:00:00Z");

    private Clock clock;
    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        clock = mock(Clock.class);
        when(clock.instant()).thenReturn(START);
        service = new LoginAttemptService(clock);
    }

    @Test
    void shouldBlockAfterFiveFailures() {

        failTimes(4);
        assertDoesNotThrow(() -> service.checkAllowed("maria"));

        failTimes(1);
        assertThrows(TooManyLoginAttemptsException.class, () -> service.checkAllowed("maria"));

        // Capital letters don't help, and other users are not affected
        assertThrows(TooManyLoginAttemptsException.class, () -> service.checkAllowed("MARIA"));
        assertDoesNotThrow(() -> service.checkAllowed("bob"));
    }

    @Test
    void shouldAllowLoginAgainAfterTheWait() {

        failTimes(5);
        when(clock.instant()).thenReturn(START.plus(LoginAttemptService.WINDOW).plusSeconds(1));

        assertDoesNotThrow(() -> service.checkAllowed("maria"));
    }

    @Test
    void shouldStartAgainAfterSuccessfulLogin() {

        failTimes(4);
        service.recordSuccess("maria");
        failTimes(4);

        assertDoesNotThrow(() -> service.checkAllowed("maria"));
    }

    private void failTimes(int times) {
        for (int i = 0; i < times; i++) {
            service.recordFailure("maria");
        }
    }
}
