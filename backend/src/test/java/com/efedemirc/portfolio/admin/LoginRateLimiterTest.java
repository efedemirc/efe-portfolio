package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LoginRateLimiterTest {

    private final MutableClock clock = new MutableClock();
    private final LoginRateLimiter limiter = new LoginRateLimiter(clock);

    @Test
    void blocksTheSixthAttemptUntilTheWindowEnds() {
        for (int i = 0; i < 5; i++) {
            assertThat(limiter.tryAcquire("198.51.100.1")).isEmpty();
        }
        assertThat(limiter.tryAcquire("198.51.100.1")).contains(Duration.ofMinutes(15));

        clock.advance(Duration.ofMinutes(14));
        assertThat(limiter.tryAcquire("198.51.100.1")).contains(Duration.ofMinutes(1));

        clock.advance(Duration.ofMinutes(1));
        assertThat(limiter.tryAcquire("198.51.100.1")).isEmpty();
    }

    @Test
    void countsAddressesSeparately() {
        exhaust("198.51.100.1");

        assertThat(limiter.tryAcquire("198.51.100.2")).isEmpty();
    }

    @Test
    void resetForgetsTheAttempts() {
        exhaust("198.51.100.1");
        limiter.reset("198.51.100.1");

        assertThat(limiter.tryAcquire("198.51.100.1")).isEmpty();
    }

    @Test
    void treatsAnIpv6NetworkAsOneClient() {
        exhaust("2001:db8:1:2::1");

        assertThat(limiter.tryAcquire("2001:db8:1:2:ffff::9")).isPresent();
        assertThat(limiter.tryAcquire("2001:db8:1:3::1")).isEmpty();
    }

    @Test
    void treatsAnIpv4AddressInIpv6FormAsTheSameClient() {
        exhaust("::ffff:198.51.100.1");

        assertThat(limiter.tryAcquire("198.51.100.1")).isPresent();
        assertThat(limiter.tryAcquire("::ffff:198.51.100.2")).isEmpty();
    }

    @Test
    void parallelAttemptsCannotSlipThrough() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Callable<Boolean> attempt = () -> limiter.tryAcquire("198.51.100.1").isEmpty();
            var results = executor.invokeAll(IntStream.range(0, 200).mapToObj(i -> attempt).toList());

            int allowed = 0;
            for (var result : results) {
                allowed += result.get() ? 1 : 0;
            }
            assertThat(allowed).isEqualTo(5);
        }
    }

    private void exhaust(String address) {
        for (int i = 0; i < 5; i++) {
            limiter.tryAcquire(address);
        }
    }

    private static final class MutableClock extends Clock {

        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
