package com.gsc.bm.service.session;

import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.gsc.bm.service.session.LoginThrottle.CEILING;
import static com.gsc.bm.service.session.LoginThrottle.FIRST_WAIT;
import static com.gsc.bm.service.session.LoginThrottle.FORGET;
import static com.gsc.bm.service.session.LoginThrottle.FREE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** DE-1b: the wait between wrong passwords, through the one method that REST and CONNECT share. */
class LoginThrottleTest {
    private Instant now = Instant.parse("2026-12-02T10:00:00Z");
    private final Clock clock = new Clock() {
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    };
    private final AtomicInteger checks = new AtomicInteger();
    /** Counts the password checks; «right» is the only right password. */
    private PasswordEncoder encoder = new PasswordEncoder() {
        @Override public String encode(CharSequence raw) { return "hash"; }
        @Override public boolean matches(CharSequence raw, String hash) { checks.incrementAndGet(); return "right".contentEquals(raw); }
    };
    private LoginThrottle throttle = new LoginThrottle(true, clock);
    private final UserCredentialsRepository users = mock(UserCredentialsRepository.class);

    private AuthServiceImpl auth() {
        when(users.findById(anyString())).thenAnswer(call -> {
            String name = call.getArgument(0);
            return name.startsWith("unknown") ? Optional.empty() : Optional.of(new UserCredentialsRecord(name, null, "hash", "USER"));
        });
        return new AuthServiceImpl(mock(JavaMailSender.class), encoder, users, throttle);
    }

    private static boolean login(AuthServiceImpl auth, String name, String password) {
        try { return auth.getAuthTokenOrFail(name, password).getName().equals(name); }
        catch (BadCredentialsException e) { return false; }
    }

    private void wrong(AuthServiceImpl auth, String name, int times) {
        for (int i = 0; i < times; i++) assertFalse(login(auth, name, "wrong"));
    }

    @Test
    void theWaitGrowsUpToTheCeilingAndAnAttemptDuringItChecksNothing() {
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", FREE);
        assertEquals(FREE, checks.get());
        Duration wait = FIRST_WAIT;
        List<Duration> waits = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            int before = checks.get();
            now = now.plus(wait).minusMillis(1);
            assertFalse(login(auth, "alice", "right"), "still in the wait of " + wait);
            assertEquals(before, checks.get(), "refused without checking the password");
            now = now.plusMillis(1);
            assertFalse(login(auth, "alice", "wrong"));
            assertEquals(before + 1, checks.get(), "checked after the wait of " + wait);
            waits.add(wait);
            wait = wait.multipliedBy(2).compareTo(CEILING) > 0 ? CEILING : wait.multipliedBy(2);
        }
        assertEquals(CEILING, waits.get(waits.size() - 1));
        now = now.plus(CEILING);
        assertTrue(login(auth, "alice", "right"));
    }

    @Test
    void aBlockedAccountAnswersAsAWrongPassword() {
        AuthServiceImpl auth = auth();
        String first = assertThrows(BadCredentialsException.class, () -> auth.getAuthTokenOrFail("alice", "wrong")).getMessage();
        wrong(auth, "alice", FREE - 1);
        assertEquals(first, assertThrows(BadCredentialsException.class, () -> auth.getAuthTokenOrFail("alice", "right")).getMessage());
        assertTrue(login(auth, "bob", "right"), "another account is not touched");
    }

    @Test
    void aRightPasswordClearsTheCount() {
        AuthServiceImpl auth = auth();
        for (int round = 0; round < 3; round++) {
            wrong(auth, "alice", FREE - 1);
            assertTrue(login(auth, "alice", "right"), "round " + round);
            assertEquals(0, throttle.tracked());
        }
        // After waits too: the count starts again from nothing, not from where it was.
        wrong(auth, "alice", FREE);
        now = now.plus(FIRST_WAIT);
        assertTrue(login(auth, "alice", "right"));
        wrong(auth, "alice", FREE - 1);
        assertTrue(login(auth, "alice", "right"));
    }

    @Test
    void validateThenConnectWithTwoTyposIsNeverBlocked() {
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", 2);
        assertTrue(login(auth, "alice", "right"), "validate");
        assertTrue(login(auth, "alice", "right"), "CONNECT");
    }

    @Test
    void theCountIsForgottenAfterAQuietTimeLongerThanWaitingWouldCost() {
        assertTrue(FORGET.compareTo(CEILING.multipliedBy(FREE)) > 0, "waiting for it gives an attacker no more attempts");
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", FREE);
        now = now.plus(FORGET);
        wrong(auth, "alice", FREE - 1);
        assertTrue(login(auth, "alice", "right"));
    }

    @Test
    void refusedAttemptsDoNotExtendTheWait() {
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", FREE);
        for (int i = 0; i < 50; i++) { now = now.plusMillis(90); assertFalse(login(auth, "alice", "right")); }
        now = now.plus(FIRST_WAIT);
        assertTrue(login(auth, "alice", "right"));
    }

    @Test
    void manyNamesUseNoMemoryAndClearNoWait() {
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", FREE);
        for (int i = 0; i < 20_000; i++) assertFalse(login(auth, "unknown" + i, "wrong"));
        assertEquals(1, throttle.tracked(), "only a registered account takes room");
        assertFalse(login(auth, "alice", "right"), "alice is still waiting");
    }

    @Test
    void attemptsSentTogetherDoNotPassTheLimit() throws Exception {
        CountDownLatch inside = new CountDownLatch(FREE), release = new CountDownLatch(1);
        encoder = new PasswordEncoder() {
            @Override public String encode(CharSequence raw) { return "hash"; }
            @Override public boolean matches(CharSequence raw, String hash) {
                checks.incrementAndGet();
                inside.countDown();
                try { assertTrue(release.await(10, TimeUnit.SECONDS)); } catch (InterruptedException e) { throw new IllegalStateException(e); }
                return false;
            }
        };
        AuthServiceImpl auth = auth();
        var pool = Executors.newFixedThreadPool(32);
        try {
            List<Future<Boolean>> answers = new ArrayList<>();
            for (int i = 0; i < 32; i++) answers.add(pool.submit(() -> login(auth, "alice", "wrong")));
            assertTrue(inside.await(10, TimeUnit.SECONDS));
            // Every other attempt is refused while the first ones are still being checked: wait for those answers.
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (answers.stream().filter(Future::isDone).count() < 32 - FREE && System.nanoTime() < deadline) Thread.sleep(5);
            assertEquals(FREE, checks.get());
            release.countDown();
            for (Future<Boolean> answer : answers) assertFalse(answer.get(10, TimeUnit.SECONDS));
            assertEquals(FREE, checks.get());
            // After the wait, one at a time.
            assertFalse(login(auth, "alice", "wrong"));
            assertEquals(FREE, checks.get());
        } finally { release.countDown(); pool.shutdownNow(); }
    }

    @Test
    void afterTheWaitOnlyOneAttemptAtATimeIsChecked() throws Exception {
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", FREE);
        now = now.plus(FIRST_WAIT);
        CountDownLatch inside = new CountDownLatch(1), release = new CountDownLatch(1);
        encoder = new PasswordEncoder() {
            @Override public String encode(CharSequence raw) { return "hash"; }
            @Override public boolean matches(CharSequence raw, String hash) {
                checks.incrementAndGet();
                inside.countDown();
                try { release.await(10, TimeUnit.SECONDS); } catch (InterruptedException e) { throw new IllegalStateException(e); }
                return false;
            }
        };
        AuthServiceImpl slow = auth();
        var pool = Executors.newFixedThreadPool(1);
        try {
            Future<Boolean> first = pool.submit(() -> login(slow, "alice", "wrong"));
            assertTrue(inside.await(10, TimeUnit.SECONDS));
            assertFalse(login(slow, "alice", "wrong"));
            assertEquals(FREE + 1, checks.get());
            release.countDown();
            assertFalse(first.get(10, TimeUnit.SECONDS));
        } finally { release.countDown(); pool.shutdownNow(); }
    }

    @Test
    void aCheckThatBreaksCountsAsNothingAndLeavesNoTrace() {
        encoder = new PasswordEncoder() {
            @Override public String encode(CharSequence raw) { return "hash"; }
            @Override public boolean matches(CharSequence raw, String hash) { throw new IllegalStateException("broken"); }
        };
        AuthServiceImpl auth = auth();
        for (int i = 0; i < 3 * FREE; i++) assertThrows(IllegalStateException.class, () -> auth.getAuthTokenOrFail("alice", "wrong"));
        assertEquals(0, throttle.tracked());
    }

    @Test
    void whenItIsOffNothingChanges() {
        throttle = new LoginThrottle(false, clock);
        AuthServiceImpl auth = auth();
        wrong(auth, "alice", 10 * FREE);
        assertTrue(login(auth, "alice", "right"));
        assertEquals(10 * FREE + 1, checks.get());
        assertEquals(0, throttle.tracked());
    }
}
