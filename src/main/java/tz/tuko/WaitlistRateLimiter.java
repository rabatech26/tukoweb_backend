package tz.tuko;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WaitlistRateLimiter {
    private final ConcurrentHashMap<String, Bucket> clients = new ConcurrentHashMap<>();
    private final int maxRequests;
    private final long windowSeconds;
    private final Clock clock = Clock.systemUTC();

    public WaitlistRateLimiter(@Value("${app.waitlist.rate-limit.max-requests:5}") int maxRequests,
                               @Value("${app.waitlist.rate-limit.window-seconds:60}") long windowSeconds) {
        this.maxRequests = maxRequests; this.windowSeconds = windowSeconds;
    }

    public boolean allow(String key) {
        Instant now = clock.instant();
        Bucket bucket = clients.compute(key, (ignored, current) -> current == null || current.startedAt().plusSeconds(windowSeconds).isBefore(now)
                ? new Bucket(now, 1) : new Bucket(current.startedAt(), current.count() + 1));
        return bucket.count() <= maxRequests;
    }

    private record Bucket(Instant startedAt, int count) {}
}
