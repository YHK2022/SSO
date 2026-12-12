package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.OAuth2Authorization;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OAuth2AuthorizationRepository extends JpaRepository<OAuth2Authorization, String> {

    // Find by opaque access token value
    Optional<OAuth2Authorization> findByAccessTokenValue(String accessTokenValue);

    // Find by opaque refresh token value
    Optional<OAuth2Authorization> findByRefreshTokenValue(String refreshTokenValue);

    // All active tokens for a user
    List<OAuth2Authorization> findByPrincipalName(String principalName);

    // All active tokens for a registered client
    List<OAuth2Authorization> findByRegisteredClientId(String registeredClientId);

    // Expired access tokens — useful for a cleanup job
    @Query("""
            SELECT a FROM OAuth2Authorization a
            WHERE a.accessTokenExpiresAt IS NOT NULL
              AND a.accessTokenExpiresAt < :now
            """)
    List<OAuth2Authorization> findExpiredAccessTokens(Instant now);

    // Tokens by grant type
    List<OAuth2Authorization> findByAuthorizationGrantType(String authorizationGrantType);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE oauth2_authorization SET access_token_expires_at =:now, refresh_token_expires_at =:now WHERE access_token_value =:accessToken
        """, nativeQuery = true)
    void invalidateAccessToken(String accessToken, Instant now);
}