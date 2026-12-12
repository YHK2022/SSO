package tz.go.uaa.application.config.rateLimit;

import tz.go.uaa.application.utils.UtilFunctionality;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Intercepts every HTTP request and enforces per-IP rate limits.
 *
 * <p>Responds with {@code 429 Too Many Requests} and standard
 * {@code Retry-After} / {@code X-RateLimit-*} headers when the bucket
 * for the client IP is exhausted.</p>
 *
 * <p>{@link Order} is set to a high priority ({@code 1}) so this filter
 * runs before any security or authentication filters — you may adjust
 * the order to suit your filter chain.</p>
 */
@Component
@Order(1)
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;

    public RateLimitFilter(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String currentPath = request.getRequestURI();
        String clientIp = UtilFunctionality.getClientIpAddress(request);
        log.info("[RateLimitFilter] :: Resolved Client IP address : {} for Route : {}", clientIp, request.getRequestURI());

        // 1. Find if the current request path matches any configured rule
        Optional<RateLimitProperties.Rule> matchedRule = rateLimiterService.findRateLimitMatchingRule(currentPath);
        if (matchedRule.isPresent()) {

            // 2. Identify client and generate a unique cache key for this specific rule and request-source-ip
            String bucketKey = matchedRule.get().getUriList().isEmpty()
                    ? clientIp
                    : clientIp + ":" + matchedRule.get().getUriList().getFirst();

            long remaining = rateLimiterService.availableTokens(bucketKey, matchedRule.get());
            if (!rateLimiterService.tryConsume(bucketKey, matchedRule.get())) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.addHeader("X-RateLimit-Remaining", "0");
                response.addHeader("Retry-After", "60"); // seconds; align with refill period
                response.getWriter().write("""
                        {
                            "status":429,
                            "error":"Too Many Requests",
                            "message":"Rate limit exceeded. Please retry later."
                        }
                        """
                );
                return;
            }

            // Attach informational headers on allowed requests
            response.addHeader("X-RateLimit-Remaining", String.valueOf(remaining - 1));
        }

        filterChain.doFilter(request, response);
    }

}