package tz.go.uaa.application.config;

import tz.go.uaa.application.utils.UtilFunctionality;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.time.Instant;
import java.util.Objects;

/**
 * Generates structured opaque tokens in the format:
 * <p>
 * Access token:  random-uuid-value
 * Refresh token: random-uuid-value
 * <p>
 * The prefix makes tokens immediately identifiable in logs and DB,
 * while the random suffix keeps them cryptographically unpredictable.
 */
public class CustomAccessTokenGenerator implements OAuth2TokenGenerator<OAuth2AccessToken> {

    @Override
    public OAuth2AccessToken generate(OAuth2TokenContext context) {
        // Only handle opaque access — let other generators handle JWTs
        if (!Objects.equals(OAuth2TokenType.ACCESS_TOKEN, context.getTokenType()))
            return null;

        if (context.getRegisteredClient() == null)
            return null;

        String tokenValue = UtilFunctionality.UUIDv7Generate().toString();
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(
                context.getRegisteredClient()
                        .getTokenSettings()
                        .getAccessTokenTimeToLive()
                );

        return new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                tokenValue,
                issuedAt,
                expiresAt,
                context.getAuthorizedScopes()
        );
    }
}