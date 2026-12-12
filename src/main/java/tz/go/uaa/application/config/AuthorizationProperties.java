package tz.go.uaa.application.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;


@Configuration
@Getter
@Setter
@ConfigurationProperties(prefix = "auth")
public class AuthorizationProperties {

    private Token token = new Token();
    private Config config = new Config();

    @Getter
    @Setter
    public static class Config {
        private int LOCKOUT_TIME_IN_MINUTES = 15;
        private int MAX_LOGIN_ATTEMPTS = 5;
        private int PASSWORD_RESET_LIFESPAN_IN_HOURS = 2;
    }

    @Getter
    @Setter
    public static class Oauth2 {
        private String redirectUri;
        private String authorizationServerIssuer;
        private Duration accessTokenTimeToLive = Duration.ofMinutes(30);
        private Duration refreshTokenTimeToLive = Duration.ofMinutes(60);
        private Integer clientSecretExpireTimeInDays = 90;
        private boolean reuseRefreshTokens = false;
    }

    @Getter
    @Setter
    public static class UserSession {
        private boolean activeSessionInvalidatedOnNewLogin = true;
    }

    @Getter
    @Setter
    public static class Token {
        private UserSession session = new UserSession();
        private Oauth2 oauth2 = new Oauth2();
    }
}
