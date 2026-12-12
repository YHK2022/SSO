package tz.go.uaa.application.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2TokenIntrospectionAuthenticationToken;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Configuration
@Slf4j
public class CustomIntrospectionAuthenticationProvider implements AuthenticationProvider {

    private final OAuth2AuthorizationService authorizationService;

    public CustomIntrospectionAuthenticationProvider(OAuth2AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @Override
    public Authentication authenticate(@NonNull Authentication authentication) {
        log.info("=== [CustomIntrospectionAuthenticationProvider] :: authentication at {} ===", LocalDateTime.now());
        OAuth2TokenIntrospectionAuthenticationToken introspectionAuth = (OAuth2TokenIntrospectionAuthenticationToken) authentication;
        String token = introspectionAuth.getToken();
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null)
            throw new BadCredentialsException("Invalid or Expired token");

        var accessToken = authorization.getAccessToken();
        boolean active = accessToken != null &&
                Objects.requireNonNull(accessToken.getToken().getExpiresAt()).isAfter(Instant.now());
        if (!active)
            throw new BadCredentialsException("Invalid or Expired token");

        log.info("accessToken is active {}", true);
        authentication.setAuthenticated(true);
        return new OAuth2TokenIntrospectionAuthenticationToken(
                token,
                authentication,
                Optional.ofNullable(accessToken.getToken())
                        .filter(a -> a.getTokenType() != null)
                        .map(a -> a.getTokenType().toString()).orElse(null),
                Map.of("active", true)
        );
    }

    @Override
    public boolean supports(@NonNull Class<?> authentication) {
        return OAuth2TokenIntrospectionAuthenticationToken.class.isAssignableFrom(authentication);
    }
}