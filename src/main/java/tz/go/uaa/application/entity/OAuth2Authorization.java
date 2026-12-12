package tz.go.uaa.application.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;


//TODO: Modify setter for jsonb - columns
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "oauth2_authorization")
public class OAuth2Authorization {

    @Id
    @Column(length = 100, nullable = false)
    private String id = UUID.randomUUID().toString();

    @Column(name = "registered_client_id", length = 100, nullable = false)
    private String registeredClientId;

    /**
     * The authenticated user's name (or clientId for client_credentials).
     */
    @Column(name = "principal_name", length = 200, nullable = false)
    private String principalName;

    /**
     * The grant type used: "authorization_code", "client_credentials", "refresh_token".
     */
    @Column(name = "authorization_grant_type", length = 100, nullable = false)
    private String authorizationGrantType;

    /**
     * Space-separated scopes actually authorized by the user.
     */
    @Column(name = "authorized_scopes", length = 1000)
    private String authorizedScopes;

    /**
     * Serialized Authentication object + any extra attributes stored at
     * authorization time (e.g. original request params, nonce).
     * Spring uses Java serialization wrapped in Base64 by default.
     */
    @Lob
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributes", columnDefinition = "jsonb")
    private Map<String, Object> attributes;

    /**
     * The state parameter from the original /oauth2/authorize request.
     * Cleared after the authorization code is issued.
     */
    @Column(name = "state", length = 500)
    private String state;

    // ── Authorization code ────────────────────────────────────────────────────

    @Lob
    @Column(name = "authorization_code_value", columnDefinition = "TEXT")
    private String authorizationCodeValue;

    @Column(name = "authorization_code_issued_at")
    private Instant authorizationCodeIssuedAt;

    @Column(name = "authorization_code_expires_at")
    private Instant authorizationCodeExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "authorization_code_metadata", columnDefinition = "jsonb")
    private Map<String, Object> authorizationCodeMetadata;

    // ── Access token (your opaque value) ─────────────────────────
    @Column(name = "access_token_value")
    private String accessTokenValue;

    @Column(name = "access_token_issued_at")
    private Instant accessTokenIssuedAt;

    @Column(name = "access_token_expires_at")
    private Instant accessTokenExpiresAt;

    /**
     * JSON: {"metadata.token.invalidated": false}
     * Set to true when token is revoked.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "access_token_metadata", columnDefinition = "jsonb")
    private Map<String, Object> accessTokenMetadata;

    @Column(name = "access_token_type", length = 100)
    private String accessTokenType;

    @Column(name = "access_token_scopes", length = 1000)
    private String accessTokenScopes;

    // ── OIDC id_token (always a signed JWT) ───────────────────────────────────

    @Lob
    @Column(name = "oidc_id_token_value", columnDefinition = "TEXT")
    private String oidcIdTokenValue;

    @Column(name = "oidc_id_token_issued_at")
    private Instant oidcIdTokenIssuedAt;

    @Column(name = "oidc_id_token_expires_at")
    private Instant oidcIdTokenExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "oidc_id_token_metadata", columnDefinition = "jsonb")
    private Map<String, Object> oidcIdTokenMetadata;

    /**
     * JSON blob of the claims embedded in the id_token.
     * e.g. {"sub":"alice","email":"alice@example.com","roles":["ROLE_USER"]}
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "oidc_id_token_claims", columnDefinition = "jsonb")
    private Map<String, Object> oidcIdTokenClaims;

    @Column(name = "refresh_token_value")
    private String refreshTokenValue;

    @Column(name = "refresh_token_issued_at")
    private Instant refreshTokenIssuedAt;

    @Column(name = "refresh_token_expires_at")
    private Instant refreshTokenExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "refresh_token_metadata", columnDefinition = "jsonb")
    private Map<String, Object> refreshTokenMetadata;


    // ── Device code (only populated when device_code grant is used) ───────────
    @Lob
    @Column(name = "user_code_value", columnDefinition = "TEXT")
    private String userCodeValue;

    @Column(name = "user_code_issued_at")
    private Instant userCodeIssuedAt;

    @Column(name = "user_code_expires_at")
    private Instant userCodeExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "user_code_metadata", columnDefinition = "json")
    private Map<String, Object> userCodeMetadata;

    @Lob
    @Column(name = "device_code_value", columnDefinition = "TEXT")
    private String deviceCodeValue;

    @Column(name = "device_code_issued_at")
    private Instant deviceCodeIssuedAt;

    @Column(name = "device_code_expires_at")
    private Instant deviceCodeExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "device_code_metadata", columnDefinition = "jsonb")
    private Map<String, Object> deviceCodeMetadata;


    // ── Convenience: check token states ──────────────────────────────────────
    @Transient
    public boolean isAccessTokenActive() {
        return accessTokenValue != null
                && accessTokenExpiresAt != null
                && Instant.now().isBefore(accessTokenExpiresAt)
                && isValid(accessTokenMetadata);
    }

    @Transient
    public boolean isRefreshTokenActive() {
        return refreshTokenValue != null
                && refreshTokenExpiresAt != null
                && Instant.now().isBefore(refreshTokenExpiresAt)
                && isValid(refreshTokenMetadata);
    }

    private boolean isValid(Map<String, Object> metadata) {
        if (metadata == null) return true;
        // metadata JSON contains "metadata.token.invalidated": true when revoked
        return metadata.get("metadata.token.invalidated") == null || !Boolean.parseBoolean((String) metadata.get("metadata.token.invalidated"));
    }
}