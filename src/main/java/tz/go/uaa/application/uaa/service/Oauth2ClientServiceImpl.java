package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.AuthorizationProperties;
import tz.go.uaa.application.config.Uuid7PsqlGenerator;
import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.uaa.dto.Oauth2ClientDto;
import tz.go.uaa.application.uaa.dto.Oauth2ClientPasswordDto;
import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import tz.go.uaa.application.enums.Oauth2ClientPermission;
import tz.go.uaa.application.uaa.repository.OAuth2RegisteredClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class Oauth2ClientServiceImpl implements Oauth2ClientService {

    private final RegisteredClientRepository registeredClientRepository;
    private final OAuth2RegisteredClientRepository registeredOauth2ClientRepository;
    private final Uuid7PsqlGenerator uuid7Generator;
    private final PasswordEncoder passwordEncoder;
    private final AuthorizationProperties authProps;
    private final LoggedInUserService loggedInUserService;

    @Override
    public ResponseEntity<Boolean> seedDefaultRegisteredOauth2Clients() {
        try {
            // Seed default Clients
            String clientPK = Optional.ofNullable(registeredClientRepository.findByClientId("demo-client")).map(RegisteredClient::getId)
                    .orElse(uuid7Generator.generateUuid());
            RegisteredClient client = RegisteredClient.withId(clientPK)
                    .clientId("demo-client")
                    .clientName("public-client")
                    .clientSecret(passwordEncoder.encode("demo-secret"))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST) // public client
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)  // Authorization: Basic header
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .redirectUri("http://localhost:8080/oauth2/callback")
                    .redirectUri("https://oauth.pstmn.io/v1/callback")
                    .scope(OidcScopes.OPENID)
                    .scope(OidcScopes.PROFILE)
                    .scope("read")
                    .scope("write")
                    // 🔥 OPAQUE TOKEN
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                            .accessTokenTimeToLive(authProps.getToken().getOauth2().getAccessTokenTimeToLive())
                            .refreshTokenTimeToLive(authProps.getToken().getOauth2().getRefreshTokenTimeToLive())
                            .reuseRefreshTokens(authProps.getToken().getOauth2().isReuseRefreshTokens())
                            .build())
                    // 🔥 PKCE required
                    .clientSettings(
                            ClientSettings.builder()
                                    .requireProofKey(false) // 🔥 OAuth 2.1
                                    .requireAuthorizationConsent(true)
                                    .build()
                    ).build();

            // ── Client 2: client_credentials (machine-to-machine, no user involved)
            String client2PK = Optional.ofNullable(registeredClientRepository.findByClientId("m2m-client")).map(RegisteredClient::getId)
                    .orElse(uuid7Generator.generateUuid());
            RegisteredClient m2mClient = RegisteredClient.withId(client2PK)
                    .clientId("m2m-client")
                    .clientSecret(passwordEncoder.encode("secret"))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .scope("read")
                    .scope("write")
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenFormat(OAuth2TokenFormat.REFERENCE)   // opaque
                            .accessTokenTimeToLive(authProps.getToken().getOauth2().getAccessTokenTimeToLive())
                            .build()
                    )
                    .build();

            registeredClientRepository.save(client);
            registeredClientRepository.save(m2mClient);

            // Update Authorities
            Optional<OAuth2RegisteredClient> publicClient0 = registeredOauth2ClientRepository.findById(client.getId());
            if (publicClient0.isPresent()) {
                val authorities = List.of(Oauth2ClientPermission.ROLE_TRUSTED_CLIENT_PUBLIC.name());
                publicClient0.get().setAuthorities(String.join(",", authorities));
                registeredOauth2ClientRepository.save(publicClient0.get());
            }

            Optional<OAuth2RegisteredClient> m2mClient0 = registeredOauth2ClientRepository.findById(m2mClient.getId());
            if (m2mClient0.isPresent()) {
                val authorities = List.of(
                        Oauth2ClientPermission.ROLE_TRUSTED_CLIENT.name(),
                        Oauth2ClientPermission.ROLE_TRUSTED_CLIENT_PUBLIC.name(),
                        Oauth2ClientPermission.ROLE_TRUSTED_CLIENT_FOR_EXT_SYSTEM.name()
                );
                m2mClient0.get().setAuthorities(String.join(",", authorities));
                registeredOauth2ClientRepository.save(m2mClient0.get());
            }

            return ResponseEntity.ok(true);
        } catch (Exception ex) {
            log.error("[Oauth2ClientServiceImpl.seedDefaultRegisteredOauth2Clients] Operation Error!", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @Override
    public ResponseEntity<Oauth2ClientDto> generateOauth2Client() {
        try {
            String oauth2ClientId = uuid7Generator.generateUuid();
            String password = uuid7Generator.generateUuid();
            RegisteredClient generatedClient = RegisteredClient.withId(uuid7Generator.generateUuid())
                    .clientId(oauth2ClientId)
                    .clientName(oauth2ClientId)
                    .clientSecret(passwordEncoder.encode(password))
                    .clientIdIssuedAt(Instant.now())
                    .clientSecretExpiresAt(Instant.now().plus(authProps.getToken().getOauth2().getClientSecretExpireTimeInDays(), ChronoUnit.DAYS))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .scope("read")
                    .scope("write")
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                            .accessTokenTimeToLive(authProps.getToken().getOauth2().getAccessTokenTimeToLive())
                            .refreshTokenTimeToLive(authProps.getToken().getOauth2().getRefreshTokenTimeToLive())
                            .reuseRefreshTokens(authProps.getToken().getOauth2().isReuseRefreshTokens())
                            .build())
                    // 🔥 PKCE required
                    .clientSettings(
                            ClientSettings.builder()
                                    .requireProofKey(false) // 🔥 OAuth 2.1
                                    .requireAuthorizationConsent(true)
                                    .build()
                    ).build();

            registeredClientRepository.save(generatedClient);

            Optional<OAuth2RegisteredClient> generatedClient0 = registeredOauth2ClientRepository.findById(generatedClient.getId());
            if (generatedClient0.isEmpty())
                return ResponseEntity.notFound().build();

            generatedClient0.get().setAuthorities(Oauth2ClientPermission.ROLE_TRUSTED_CLIENT.name());
            registeredOauth2ClientRepository.save(generatedClient0.get());

            Oauth2ClientPasswordDto clientPasswordDto = Oauth2ClientPasswordDto.builder()
                    .id(generatedClient.getId())
                    .clientId(generatedClient.getClientId())
                    .clientSecret(password)
                    .build();

            generatedClient0.get().setOauth2ClientPasswordDto(clientPasswordDto);

            return ResponseEntity.ok(new Oauth2ClientDto(generatedClient0.get()));
        } catch (Exception ex) {
            log.error("[Oauth2ClientServiceImpl.reGenerateOauth2ClientSecrete] Operation Error!", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @Override
    public ResponseEntity<Oauth2ClientPasswordDto> reGenerateOauth2ClientSecrete(String id) {
        try {
            if (id == null)
                return ResponseEntity.badRequest().build();

            Optional<OAuth2RegisteredClient> optional = registeredOauth2ClientRepository.findById(id);
            if (optional.isEmpty())
                return ResponseEntity.notFound().build();

            Oauth2ClientPasswordDto clientPasswordDto = Oauth2ClientPasswordDto.builder()
                    .id(optional.get().getId())
                    .clientId(optional.get().getClientId())
                    .clientSecret(uuid7Generator.generateUuid())
                    .build();

            optional.get().setClientSecret(passwordEncoder.encode(clientPasswordDto.getClientSecret()));
            optional.get().setClientSecretExpiresAt(Instant.now().plus(authProps.getToken().getOauth2().getClientSecretExpireTimeInDays(), ChronoUnit.DAYS));
            registeredOauth2ClientRepository.save(optional.get());

            return ResponseEntity.ok(clientPasswordDto);
        } catch (Exception ex) {
            log.error("[Oauth2ClientServiceImpl.reGenerateOauth2ClientSecrete] Operation Error!", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @Override
    public ResponseEntity<Oauth2ClientDto> findRegisteredClient(String id) {
        try {
            log.info("[OAuth2RegisteredClient] :: Checking if Client is Logged in {}", loggedInUserService.isClientLoggedIn());
            var loggedInUser = loggedInUserService.getLoggedInUser();
            System.out.println(loggedInUser.getAuthorities());
            if (id == null)
                return ResponseEntity.badRequest().build();

            Optional<OAuth2RegisteredClient> optional = registeredOauth2ClientRepository.findById(id);
            return optional.map(data -> ResponseEntity.ok(new Oauth2ClientDto(data))).orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception ex) {
            log.error("[Oauth2ClientServiceImpl.findRegisteredClient] Operation Error!", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @Override
    public ResponseEntity<Boolean> delete(String id) {
        try {
            if (id == null)
                return ResponseEntity.badRequest().build();

            Optional<OAuth2RegisteredClient> optional = registeredOauth2ClientRepository.findById(id);
            return optional.map(_ -> ResponseEntity.status(HttpStatus.FORBIDDEN).body(true))
                    .orElseGet(() -> ResponseEntity.notFound().build());
            // TODO: delete Login, accommodate later
        } catch (Exception ex) {
            log.error("[Oauth2ClientServiceImpl.delete] Operation Error!", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}