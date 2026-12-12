package tz.go.uaa.application.entity;

import io.leangen.graphql.annotations.GraphQLIgnore;
import tz.go.uaa.application.uaa.dto.Oauth2ClientPasswordDto;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "oauth2_registered_client")
public class OAuth2RegisteredClient {

    @Id
    @Column(length = 100, nullable = false)
    private String id;

    @Column(name = "client_id", length = 100, nullable = false, unique = true)
    private String clientId;

    @Column(name = "client_id_issued_at", nullable = false, columnDefinition = "TIMESTAMP")
    private Instant clientIdIssuedAt = Instant.now();

    @GraphQLIgnore
    @Column(name = "client_secret", length = 200)
    private String clientSecret;

    @Column(name = "client_secret_expires_at")
    private Instant clientSecretExpiresAt;

    @Column(name = "client_name", length = 200, nullable = false)
    private String clientName;

    /**
     * Comma-separated list of authentication methods.
     * e.g. "client_secret_basic,client_secret_post"
     */
    @Column(name = "client_authentication_methods", length = 1000, nullable = false)
    private String clientAuthenticationMethods;

    /**
     * Comma-separated list of grant types.
     * e.g. "authorization_code,refresh_token,client_credentials"
     */
    @Column(name = "authorization_grant_types", length = 1000, nullable = false)
    private String authorizationGrantTypes;

    @Column(name = "redirect_uris", length = 1000)
    private String redirectUris;

    @Column(name = "post_logout_redirect_uris", length = 1000)
    private String postLogoutRedirectUris;

    /**
     * Comma-separated list of scopes.
     * e.g. "openid,profile,email,read,write"
     */
    @Column(name = "scopes", length = 1000, nullable = false)
    private String scopes;

    @GraphQLIgnore
    @Column(name = "authorities")
    private String authorities;

    /**
     * JSON blob — serialized ClientSettings.
     * e.g. {"requireProofKey":true,"requireAuthorizationConsent":true}
     */
    @Column(name = "client_settings", length = 2000, nullable = true)
    private String clientSettings;

    /**
     * JSON blob — serialized TokenSettings.
     * e.g. {"accessTokenFormat":{"value":"reference"},"accessTokenTimeToLive":1800}
     */
    @Column(name = "token_settings", length = 2000, nullable = false)
    private String tokenSettings;

    @Transient
    private Oauth2ClientPasswordDto oauth2ClientPasswordDto;

}