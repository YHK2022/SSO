package tz.go.uaa.application.config;

import tz.go.uaa.application.uaa.repository.OAuth2AuthorizationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;


@Configuration
@EnableWebSecurity
public class AuthorizationServerSecurityConfig {

    private final JdbcTemplate jdbcTemplate;
    private final JdbcUserDetails jdbcUserDetails;
    private final OAuth2AuthorizationRepository authRepository;

    public AuthorizationServerSecurityConfig(JdbcTemplate jdbcTemplate, JdbcUserDetails jdbcUserDetails, OAuth2AuthorizationRepository authRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.jdbcUserDetails = jdbcUserDetails;
        this.authRepository = authRepository;
    }


    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer configurer = new OAuth2AuthorizationServerConfigurer();
        http
                .securityMatcher(configurer.getEndpointsMatcher())
                .with(configurer, server -> server
                        // .oidc(Customizer.withDefaults())  // 🔥 Enable OpenID Connect
                        .authorizationEndpoint(endpoint -> endpoint
                                .consentPage("/oauth2/consent")   // ← controller URL
                        )
                        .tokenIntrospectionEndpoint(opaqueTokenAuthProvider -> opaqueTokenAuthProvider
                                .authenticationProvider(opaqueTokenAuthProvider())
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/oauth2/introspect"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/authenticate"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                )
                .oauth2ResourceServer(server -> server.opaqueToken(Customizer.withDefaults()))
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(configurer.getEndpointsMatcher())
                );
        return http.build();
    }

    // ── 3. Authorization service (stores tokens — required for opaque introspection)
    @Bean
    public OAuth2AuthorizationService authorizationService(RegisteredClientRepository registeredClientRepository) {
        return new JdbcOAuth2AuthorizationService(jdbcTemplate, registeredClientRepository);
    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(RegisteredClientRepository registeredClientRepository) {
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, registeredClientRepository);
    }

    // ── 4. Registered clients ─────────────────────────────────────────────────
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    // ── Authorization server metadata ─────────────────────────────────────
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer("http://localhost:8080")   // Must match what clients expect
                .build();
    }

    // ── Custom token generators ──────────────────────────────────────────────────
    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator() {
        return new DelegatingOAuth2TokenGenerator(
                new CustomAccessTokenGenerator(),   // handles BEARER opaque access tokens
                new CustomRefreshTokenGenerator()  // handles refresh tokens
        );
    }

    @Bean
    public CustomIntrospectionAuthenticationProvider opaqueTokenAuthProvider() {
        return new CustomIntrospectionAuthenticationProvider(
                authorizationService(registeredClientRepository())
        );
    }

}