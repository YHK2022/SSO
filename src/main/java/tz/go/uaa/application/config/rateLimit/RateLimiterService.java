package tz.go.uaa.application.config.rateLimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages one Bucket4j {@link Bucket} per client IP address.
 *
 * <p>Buckets are lazily created on first request and evicted from the
 * in-memory map after {@code cacheTtlMinutes} of inactivity, preventing
 * unbounded memory growth.</p>
 *
 * <p>Thread-safe: {@link ConcurrentHashMap#computeIfAbsent} guarantees a
 * single bucket is created per key under concurrent access.</p>
 */
@Service
public class RateLimiterService {

    /**
     * Stores the bucket AND the last-access timestamp for eviction.
     */
    private final Map<String, BucketEntry> buckets = new ConcurrentHashMap<>();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final RateLimitProperties props;

    public RateLimiterService(RateLimitProperties props) {
        this.props = props;

        // Run eviction every half of the TTL period
        long evictionIntervalMinutes = Math.max(1, props.getCacheTtlMinutes() / 2);

        /** Background thread that evicts stale buckets. */
        ScheduledExecutorService evictionScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "rate-limit-eviction");
            t.setDaemon(true);
            return t;
        });
        evictionScheduler.scheduleAtFixedRate(
                this::evictStaleBuckets,
                evictionIntervalMinutes,
                evictionIntervalMinutes,
                TimeUnit.MINUTES
        );
    }

    /**
     * Attempt to consume one token from the bucket assigned to {@code ip}.
     *
     * @param bucketKey client IP address (already resolved/forwarded) and uri-matching req-path
     * @param rule      RateLimitProperties.Rule
     * @return {@code true} if the request is allowed; {@code false} if rate-limited
     */
    public boolean tryConsume(String bucketKey, RateLimitProperties.Rule rule) {
        BucketEntry entry = buckets.computeIfAbsent(bucketKey, _ -> this.newEntry(rule));
        entry.touch();
        return entry.bucket().tryConsume(1);
    }

    /**
     * Returns the number of remaining tokens for the given IP without consuming any.
     * Useful for adding {@code X-RateLimit-Remaining} response headers.
     */
    public long availableTokens(String bucketKey, RateLimitProperties.Rule rule) {
        BucketEntry entry = buckets.get(bucketKey);
        return entry == null
                ? rule.getCapacity()
                : entry.bucket().getAvailableTokens();
    }

    // -------------------------------------------------------------------------
    // Internals
    // -------------------------------------------------------------------------

    private BucketEntry newEntry(RateLimitProperties.Rule rule) {
        Refill refill = Refill.greedy(
                rule.getRefillTokens(),
                Duration.ofSeconds(rule.getRefillDurationSeconds())
        );
        Bandwidth limit = Bandwidth.classic(
                rule.getCapacity(),
                refill
        );
        Bucket bucket = Bucket.builder()
                .addLimit(limit)
                .build();
        return new BucketEntry(bucket);
    }

    private void evictStaleBuckets() {
        long ttlMillis = TimeUnit.MINUTES.toMillis(props.getCacheTtlMinutes());
        long now = System.currentTimeMillis();
        buckets.entrySet().removeIf(e -> (now - e.getValue().lastAccessedAt()) > ttlMillis);
    }

    public Optional<RateLimitProperties.Rule> findRateLimitMatchingRule(String currentPath) {
        // 1.0 Check Uri based RateLimit rules first
        var optionalRule = props.getUriRules().stream()
                .filter(rule ->
                        rule.getUriList().stream()
                                .anyMatch(pattern ->
                                        pathMatcher.match(pattern, currentPath)
                                )
                )
                .findFirst();

        // 2.0 If nothing matches, go with Global rule
        return Optional.ofNullable(optionalRule.orElse(props.getGlobalRule()));
    }

    // -------------------------------------------------------------------------
    // Inner record
    // -------------------------------------------------------------------------

    private static final class BucketEntry {

        private final Bucket bucket;
        private volatile long lastAccessedAt;

        BucketEntry(Bucket bucket) {
            this.bucket = bucket;
            this.lastAccessedAt = System.currentTimeMillis();
        }

        Bucket bucket() {
            return bucket;
        }

        long lastAccessedAt() {
            return lastAccessedAt;
        }

        void touch() {
            this.lastAccessedAt = System.currentTimeMillis();
        }
    }
}