package com.gsc.bm.service.session;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * DE-1b: a growing wait between the wrong passwords of one account, for REST and CONNECT alike. Nothing sleeps: an attempt during the
 * wait is refused without checking the password. The caller asks only for registered accounts, so there is at most one entry per
 * account and nothing to evict: trying other names cannot clear a wait. Thresholds: docs/reports/de/de-1b.md.
 */
@Component
public class LoginThrottle {
    /** Wrong passwords before the first wait. */
    public static final int FREE = 5;
    public static final Duration FIRST_WAIT = Duration.ofSeconds(5), CEILING = Duration.ofMinutes(5);
    /** Without a wrong password for this long the count restarts. Longer than FREE waits at the ceiling: waiting for it gains nothing. */
    public static final Duration FORGET = Duration.ofMinutes(30);

    private static final class Attempts {
        int failures, checking;
        Instant last = Instant.EPOCH, until = Instant.EPOCH;
    }

    private final boolean enabled;
    private final Clock clock;
    private final Map<String, Attempts> accounts = new HashMap<>();

    public LoginThrottle(@Value("${app.login-throttle.enabled:false}") boolean enabled, Clock clock) {
        this.enabled = enabled;
        this.clock = clock;
    }

    /** Whether the password is right; false, without checking it, during the wait of the account. */
    boolean check(String account, BooleanSupplier password) {
        if (!enabled) { return password.getAsBoolean(); }
        if (!admit(account)) { return false; }
        Boolean right = null;
        try {
            right = password.getAsBoolean();
            return right;
        } finally {
            done(account, right);
        }
    }

    /** The checks in progress count as wrong, so attempts sent together cannot pass more than the free ones. */
    private synchronized boolean admit(String account) {
        Attempts a = accounts.computeIfAbsent(account, k -> new Attempts());
        Instant now = clock.instant();
        if (a.failures > 0 && !now.isBefore(a.last.plus(FORGET))) { a.failures = 0; }
        boolean free = a.failures + a.checking < FREE;
        boolean waited = a.checking == 0 && !now.isBefore(a.until);
        if (!free && !waited) { return false; }
        a.checking++;
        return true;
    }

    /** Right clears the count; null is a check that broke on its own and counts as nothing. */
    private synchronized void done(String account, Boolean right) {
        Attempts a = accounts.get(account);
        a.checking--;
        if (Boolean.TRUE.equals(right)) {
            a.failures = 0;
        } else if (right != null) {
            a.failures++;
            a.last = clock.instant();
            if (a.failures >= FREE) {
                Duration wait = FIRST_WAIT.multipliedBy(1L << Math.min(a.failures - FREE, 16));
                a.until = a.last.plus(wait.compareTo(CEILING) > 0 ? CEILING : wait);
            }
        }
        if (a.failures == 0 && a.checking == 0) { accounts.remove(account); }
    }

    /** Accounts with a wrong password to remember, or a check in progress. */
    public synchronized int tracked() { return accounts.size(); }
}
