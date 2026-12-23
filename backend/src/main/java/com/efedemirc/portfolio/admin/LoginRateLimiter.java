package com.efedemirc.portfolio.admin;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Allows five login attempts per client address in 15 minutes; a successful login clears them.
 * The counters live in memory, which is enough for one server instance.
 */
@Component
public class LoginRateLimiter {

    static final int MAX_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final Clock clock;
    private final Cache<String, Attempts> attempts = Caffeine.newBuilder()
            .maximumSize(10_000) // many different addresses cannot fill the memory
            .expireAfterWrite(WINDOW)
            .build();

    public LoginRateLimiter(Clock clock) {
        this.clock = clock;
    }

    /**
     * Counts the attempt before the password is checked, so parallel requests cannot slip through.
     *
     * @return nothing if the attempt is allowed, otherwise the time to wait
     */
    public Optional<Duration> tryAcquire(String address) {
        Instant now = clock.instant();
        Attempts current = attempts.asMap().compute(clientKey(address), (key, previous) ->
                previous == null || !now.isBefore(previous.windowEnd())
                        ? new Attempts(1, now.plus(WINDOW))
                        : new Attempts(Math.min(previous.count() + 1, MAX_ATTEMPTS + 1), previous.windowEnd()));
        return current.count() <= MAX_ATTEMPTS
                ? Optional.empty()
                : Optional.of(Duration.between(now, current.windowEnd()));
    }

    public void reset(String address) {
        attempts.invalidate(clientKey(address));
    }

    /** One IPv6 customer usually owns a whole /64 network, so all of its addresses count as one client. */
    private static String clientKey(String address) {
        if (!address.contains(":")) {
            return address;
        }
        try {
            InetAddress parsed = InetAddress.getByName(address); // an IPv6 literal, so no DNS lookup
            return parsed instanceof Inet6Address
                    ? HexFormat.of().formatHex(Arrays.copyOf(parsed.getAddress(), 8))
                    : parsed.getHostAddress();
        } catch (UnknownHostException notAnAddress) {
            return address;
        }
    }

    private record Attempts(int count, Instant windowEnd) {
    }
}
