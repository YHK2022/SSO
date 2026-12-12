package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.AuthorizationProperties;
import tz.go.uaa.application.entity.OAuth2AuthorizationConsent;
import tz.go.uaa.application.uaa.repository.OAuth2AuthorizationConsentRepository;
import tz.go.uaa.application.uaa.repository.OAuth2AuthorizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContext;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;


//TODO: Add custom grant type same as deprecated password ==> Reference https://chatgpt.com/c/69db5b8f-c458-832a-a3f8-04bc7686c31d
@RequiredArgsConstructor
@Slf4j
@Service
public class UserAuthService {

    private final AuthenticationManager authenticationManager;
    private final OAuth2AuthorizationService authorizationService;
    private final RegisteredClientRepository registeredClientRepository;
    private final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;
    private final OAuth2AuthorizationConsentRepository oAuth2AuthorizationConsentRepository;
    private final OAuth2AuthorizationRepository oAuth2AuthorizationRepository;
    private final AuthorizationProperties authorizationProp;

    public Map<String, Object> authenticate(String username, String password) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var scopes = Set.of("read", "write");
        RegisteredClient registeredClient = registeredClientRepository.findByClientId("demo-client");

        AuthorizationServerContext authorizationServerContext = new AuthorizationServerContext() {
            @Override
            public String getIssuer() {
                return authorizationProp.getToken().getOauth2().getAuthorizationServerIssuer();
            }

            @Override
            public AuthorizationServerSettings getAuthorizationServerSettings() {
                return AuthorizationServerSettings.builder()
                        .issuer(authorizationProp.getToken().getOauth2().getAuthorizationServerIssuer())
                        .build();
            }
        };

        DefaultOAuth2TokenContext tokenContext = DefaultOAuth2TokenContext.builder()
                .registeredClient(registeredClient)
                .principal(authentication)
                .authorizationServerContext(
                        authorizationServerContext
                )
                .authorizedScopes(scopes)
                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrant(
                        new UsernamePasswordAuthenticationToken(username, password)
                )
                .build();

        DefaultOAuth2TokenContext refreshTokenContext = DefaultOAuth2TokenContext.builder()
                .registeredClient(registeredClient)
                .principal(authentication)
                .authorizationServerContext(
                        authorizationServerContext
                )
                .authorizedScopes(scopes)
                .tokenType(OAuth2TokenType.REFRESH_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrant(
                        new UsernamePasswordAuthenticationToken(username, password)
                )
                .build();

        OAuth2Token generatedAccessToken = tokenGenerator.generate(tokenContext);
        OAuth2Token generatedRefreshToken = tokenGenerator.generate(refreshTokenContext);

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                generatedAccessToken.getTokenValue(),
                generatedAccessToken.getIssuedAt(),
                generatedAccessToken.getExpiresAt(),
                scopes
        );

        OAuth2RefreshToken refreshToken = new OAuth2RefreshToken(
                generatedRefreshToken.getTokenValue(),
                generatedRefreshToken.getIssuedAt(),
                generatedRefreshToken.getExpiresAt()
        );

        // Save Authorization
        OAuth2Authorization authorization = OAuth2Authorization.withRegisteredClient(registeredClient)
                .principalName(authentication.getName())
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizedScopes(scopes)
                .attribute(Principal.class.getName(), authentication)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();

        authorizationService.save(authorization);

        // Save Authorization Consent
        OAuth2AuthorizationConsent consent = new OAuth2AuthorizationConsent(
                registeredClient.getId(),
                authentication.getName(),
                String.join(",", scopes.stream().map(sc -> "SCOPE_" + sc).toList())
        );
        oAuth2AuthorizationConsentRepository.save(consent);

        Map<String, Object> response = new HashMap<>();

        response.put("access_token", accessToken.getTokenValue());
        response.put("token_type", "Bearer");
        response.put("refresh_token", refreshToken.getTokenValue());
        response.put("expires_in",
                Duration.between(
                        accessToken.getIssuedAt(),
                        accessToken.getExpiresAt()
                ).getSeconds()
        );
        response.put("scope", String.join(" ", accessToken.getScopes()));

        return response;
    }

    public boolean revokeToken(String accessToken) {
        OAuth2Authorization authorization = authorizationService.findByToken(accessToken, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null || authorization.getAccessToken() == null || authorization.getAccessToken().getToken() == null)
            throw new BadCredentialsException("Invalid or Expired token");

        boolean active = Objects.requireNonNull(authorization.getAccessToken().getToken().getExpiresAt()).isAfter(Instant.now());
        if (!active)
            return true;
        // Update AccessTokenExpiryAt and RefreshTokenExpiresAt = Instant.now()
        oAuth2AuthorizationRepository.invalidateAccessToken(accessToken, Instant.now());
        return true;
    }
}
