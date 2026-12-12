package tz.go.uaa.application.config;

import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.uaa.repository.OAuth2RegisteredClientRepository;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Custom introspector that resolves opaque tokens locally using
 * OAuth2AuthorizationService — no HTTP call to /oauth2/introspect needed
 * when used inside the same application.
 * <p>
 * Adds the following extra claims to the introspection response:
 * - roles        (from granted authorities)
 * - client_id    (the registered client)
 * - token_type   ("Bearer")
 * - issued_at    (iat)
 */
@Configuration
@Slf4j
public class CustomOpaqueTokenIntrospector implements OpaqueTokenIntrospector {

    private final OAuth2AuthorizationService authorizationService;
    private final JdbcUserDetails jdbcUserDetails;
    private final OAuth2RegisteredClientRepository registeredClientRepository;

    public CustomOpaqueTokenIntrospector(OAuth2AuthorizationService authorizationService, JdbcUserDetails jdbcUserDetails,
                                         OAuth2RegisteredClientRepository registeredClientRepository) {
        this.authorizationService = authorizationService;
        this.jdbcUserDetails = jdbcUserDetails;
        this.registeredClientRepository = registeredClientRepository;
    }

    @Override
    public OAuth2AuthenticatedPrincipal introspect(String token) {
        log.info("[CustomOpaqueTokenIntrospector] :: introspection, token={} at {}", token, LocalDateTime.now());
        if (authorizationService == null)
            throw new BadOpaqueTokenException("Authorization service not initialized");

        // Look up the stored authorization by the raw token value
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null) {
            throw new BadOpaqueTokenException("Token not found");
        }

        if (authorization.getAccessToken() == null || authorization.getAccessToken().isExpired() || !authorization.getAccessToken().isActive()) {
            throw new BadOpaqueTokenException("Token is inactive or expired");
        }

        // Check if token belongs to Oauth2Client, channel to introspectOauth2ClientToken
        if (authorization.getAuthorizationGrantType().getValue().equals(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue())) {
            val oauth2Client = registeredClientRepository.findFirstById(authorization.getRegisteredClientId());
            if (oauth2Client.isEmpty())
                throw new BadOpaqueTokenException("Invalid client or token");

            return this.introspectOauth2ClientToken(authorization, oauth2Client.get(), token);
        }

        UserAccount loggedInUser = jdbcUserDetails.loadUserByUsername(authorization.getPrincipalName());
        if (loggedInUser == null) {
            log.info("[CustomOpaqueTokenIntrospector] :: Failed to load user details at {} for token {}", LocalDateTime.now(), token);
            throw new BadOpaqueTokenException("Token is inactive or expired");
        }

        // ── Build claims map ─────────────────────────────────────────────────
        Map<String, Object> claims = new HashMap<>();

        // Standard RFC 7662 claims
        claims.put("access_token", token);
        claims.put(OAuth2TokenIntrospectionClaimNames.ACTIVE, true);
        claims.put(OAuth2TokenIntrospectionClaimNames.SUB, authorization.getPrincipalName());
        claims.put(OAuth2TokenIntrospectionClaimNames.CLIENT_ID, authorization.getRegisteredClientId());
        claims.put(OAuth2TokenIntrospectionClaimNames.SCOPE, String.join(" ", authorization.getAuthorizedScopes()));
        claims.put(OAuth2TokenIntrospectionClaimNames.TOKEN_TYPE, OAuth2AccessToken.TokenType.BEARER);

        Instant issuedAt = authorization.getAccessToken().getToken().getIssuedAt();
        Instant expiresAt = authorization.getAccessToken().getToken().getExpiresAt();
        if (issuedAt != null) claims.put(OAuth2TokenIntrospectionClaimNames.IAT, issuedAt);
        if (expiresAt != null) claims.put(OAuth2TokenIntrospectionClaimNames.EXP, expiresAt);

        // ── Custom extra claims ──────────────────────────────────────────────
        // Add Custom user details
        claims.put("user_uid", loggedInUser.getUid());
        claims.put("user_phone", loggedInUser.getPhoneNumber());
        claims.put("user_inst_uid", Optional.ofNullable(loggedInUser.getInstitution()).map(Institution::getUid).orElse(null));
        claims.put("user_inst_acronym", Optional.ofNullable(loggedInUser.getInstitution()).map(Institution::getShortForm).orElse(null));
        claims.put("user_inst_name", Optional.ofNullable(loggedInUser.getInstitution()).map(Institution::getName).orElse(null));

        Collection<GrantedAuthority> authorities = new ArrayList<>(loggedInUser.getAuthorities());
        log.info("Principal={}, claims={}, attributes={}", authorization.getPrincipalName(), claims, authorization.getAttributes());
        return new OAuth2AuthenticatedPrincipal() {
            @Override
            @NonNull
            public String getName() {
                return loggedInUser.getUsername();
            }

            @Override
            public Map<String, Object> getAttributes() {
                return claims;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return authorities;
            }
        };
    }

    private OAuth2AuthenticatedPrincipal introspectOauth2ClientToken(String token) {
        if (authorizationService == null)
            throw new BadOpaqueTokenException("Authorization service not initialized");

        // Look up the stored authorization by the raw token value
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null || authorization.getAccessToken() == null || authorization.getAccessToken().isExpired() || !authorization.getAccessToken().isActive()) {
            log.info("Token is inactive or expired :: {}", token);
            throw new BadOpaqueTokenException("Invalid Token");
        }

        val oauth2Client = registeredClientRepository.findFirstById(authorization.getRegisteredClientId());
        if (oauth2Client.isEmpty())
            throw new BadOpaqueTokenException("Invalid client or token");

        return this.introspectOauth2ClientToken(authorization, oauth2Client.get(), token);
    }

    private OAuth2AuthenticatedPrincipal introspectOauth2ClientToken(OAuth2Authorization authorization, OAuth2RegisteredClient oauth2Client, String token) {

        // ── Build claims map ─────────────────────────────────────────────────
        Map<String, Object> claims = new HashMap<>();

        // Standard RFC 7662 claims
        claims.put("access_token", token);
        claims.put(OAuth2TokenIntrospectionClaimNames.ACTIVE, true);
        claims.put(OAuth2TokenIntrospectionClaimNames.SUB, authorization.getPrincipalName());
        claims.put(OAuth2TokenIntrospectionClaimNames.CLIENT_ID, authorization.getRegisteredClientId());
        claims.put(OAuth2TokenIntrospectionClaimNames.SCOPE, String.join(" ", authorization.getAuthorizedScopes()));
        claims.put(OAuth2TokenIntrospectionClaimNames.TOKEN_TYPE, OAuth2AccessToken.TokenType.BEARER);

        // Custom claim for OAuth2Client Token
        claims.put("oauth2_client_id", oauth2Client.getId());

        Instant issuedAt = authorization.getAccessToken().getToken().getIssuedAt();
        Instant expiresAt = authorization.getAccessToken().getToken().getExpiresAt();
        if (issuedAt != null) claims.put(OAuth2TokenIntrospectionClaimNames.IAT, issuedAt);
        if (expiresAt != null) claims.put(OAuth2TokenIntrospectionClaimNames.EXP, expiresAt);

        // Any custom attributes stored at authorization time
        Map<String, Object> attrs = authorization.getAttributes();
        if (attrs != null)
            attrs.forEach(claims::putIfAbsent); // don't override standard claims

        return new DefaultOAuth2AuthenticatedPrincipal(
                authorization.getPrincipalName(),
                claims,
                this.extractOAuth2ClientAuthorities(oauth2Client.getAuthorities())
        );
    }

    private Collection<GrantedAuthority> extractOAuth2ClientAuthorities(String authorities) {
        Collection<String> _listOfGrantedAuthorities = Optional
                .ofNullable(authorities)
                .map(rc -> Arrays.asList(rc.split(",")))
                .orElse(new ArrayList<>());

        return _listOfGrantedAuthorities.stream()
                .map(SimpleGrantedAuthority::new)
                .map(sga -> (GrantedAuthority) sga).collect(Collectors.toSet());
    }
}