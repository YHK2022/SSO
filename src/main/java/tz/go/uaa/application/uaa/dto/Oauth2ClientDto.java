package tz.go.uaa.application.uaa.dto;

import lombok.*;
import tz.go.uaa.application.entity.OAuth2RegisteredClient;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Oauth2ClientDto {

    private String id;
    private String clientId;
    private Instant clientIdIssuedAt;
    private Instant clientSecretExpiresAt;
    private String clientName;
    private String clientAuthenticationMethods;
    private String authorizationGrantTypes;
    private String redirectUris;
    private String postLogoutRedirectUris;
    private String scopes;

    public Oauth2ClientDto(OAuth2RegisteredClient registeredClient) {
        this.id = registeredClient.getId();
        this.clientId = registeredClient.getClientId();
        this.clientIdIssuedAt = registeredClient.getClientIdIssuedAt();
        this.clientSecretExpiresAt = registeredClient.getClientSecretExpiresAt();
        this.clientName = registeredClient.getClientName();
        this.clientAuthenticationMethods = registeredClient.getClientAuthenticationMethods();
        this.authorizationGrantTypes = registeredClient.getAuthorizationGrantTypes();
        this.redirectUris = registeredClient.getRedirectUris();
        this.postLogoutRedirectUris = registeredClient.getPostLogoutRedirectUris();
        this.scopes = registeredClient.getScopes();
    }
}