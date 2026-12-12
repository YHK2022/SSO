package tz.go.uaa.application.config;

import tz.go.uaa.application.utils.UtilFunctionality;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.time.Instant;

/**
 * Generates opaque refresh tokens with random uuid
 *
 */
public class CustomRefreshTokenGenerator implements OAuth2TokenGenerator<OAuth2RefreshToken> {

    @Override
    public OAuth2RefreshToken generate(OAuth2TokenContext context) {
        if (!AuthorizationGrantType.REFRESH_TOKEN.equals(context.getAuthorizationGrantType())
            && !AuthorizationGrantType.AUTHORIZATION_CODE.equals(context.getAuthorizationGrantType())) {
            return null;
        }

        // Only generate refresh token when that's what's being requested
        if (context.getTokenType() == null
                || !org.springframework.security.oauth2.server.authorization.OAuth2TokenType.REFRESH_TOKEN
                .equals(context.getTokenType())) {
            return null;
        }

        String tokenValue = UtilFunctionality.UUIDv7Generate().toString();
        Instant issuedAt  = Instant.now();
        Instant expiresAt = issuedAt.plus(
                context.getRegisteredClient()
                       .getTokenSettings()
                       .getRefreshTokenTimeToLive()
        );
        return new OAuth2RefreshToken(tokenValue, issuedAt, expiresAt);
    }
}