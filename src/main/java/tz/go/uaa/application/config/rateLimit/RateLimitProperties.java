package tz.go.uaa.application.config.rateLimit;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Rate limit settings bound from application.yml under "rate-limit".
 *
 * Example YAML:
 *
 * rate-limit:
 *   capacity: 100          # max tokens in bucket
 *   refill-tokens: 100     # tokens added per refill period
 *   refill-duration-seconds: 60   # refill period in seconds
 *   cache-ttl-minutes: 10  # how long to keep idle IP buckets
 */
@Data
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitProperties {

    private long cacheTtlMinutes = 10;

    @NotNull
    private Rule globalRule;

    private List<Rule> uriRules = new ArrayList<>();

    @Setter
    @Getter
    public static class Rule {
        private List<String> uriList = new ArrayList<>();
        private long capacity = 100;
        private long refillTokens = 100;
        private long refillDurationSeconds = 60;
    }
}