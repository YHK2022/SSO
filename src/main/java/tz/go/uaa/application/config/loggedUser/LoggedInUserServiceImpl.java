package tz.go.uaa.application.config.loggedUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.stereotype.Service;
import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.uaa.repository.OAuth2RegisteredClientRepository;
import tz.go.uaa.application.uaa.repository.UserAccountRepository;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoggedInUserServiceImpl implements LoggedInUserService {

    private final UserAccountRepository userAccountRepository;
    private final OAuth2RegisteredClientRepository registeredClientRepository;

    private BearerTokenAuthentication getAuthentication() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                log.error("******** Failed to get Authentication For LoggedIn Entity (User or Client) ********");
                throw new AccessDeniedException("Authentication is null");
            }

            if (!authentication.isAuthenticated()) {
                log.error("******** Authentication Entity is not authenticated ********");
                throw new AccessDeniedException("User is not authenticated");
            }

            if (authentication instanceof BearerTokenAuthentication bearerTokenAuth)
                return bearerTokenAuth;
            return null;
        } catch (Exception exception) {
            log.error(exception.getMessage(), exception);
            return null;
        }
    }

    @Override
    public LoggedUserDetails getLoggedInUser() {
        var bearerTokenAuth = this.getAuthentication();
        if (bearerTokenAuth == null)
            return null;

        log.info("=== BearerTokenAuthentication Logged-user {} ===", bearerTokenAuth.getName());
        var user = userAccountRepository.findFirstByUid(UUID.fromString(bearerTokenAuth.getTokenAttributes().get("user_uid").toString()));
        if (user.isPresent()) {
            var loggedUser = new LoggedUserDetails(user.get());
            loggedUser.setAuthorities(
                    bearerTokenAuth.getAuthorities().stream().map(Object::toString)
                            .filter(p -> p.startsWith("ROLE_")).toList()
            );
            return loggedUser;
        }
        return null;
    }

    @Override
    public boolean isClientLoggedIn() {
        var bearerTokenAuthentication = this.getAuthentication();
        return bearerTokenAuthentication != null && bearerTokenAuthentication.getTokenAttributes().get("oauth2_client_id") != null;
    }

    @Override
    public UserAccount getUserAccount() {
        return getLoggedInUser().getUserAccount();
    }

    @Override
    public boolean hasAnyPermission(List<String> permissions) {
        return getLoggedInUser().getAuthorities().stream().anyMatch(permissions::contains);
    }

    @Override
    public boolean hasAnyPermission(String permission) {
        return getLoggedInUser().getAuthorities().stream().anyMatch(permission::equals);
    }

    @Override
    public OAuth2RegisteredClient getLoggedInOAuth2Client() {
        var bearerTokenAuthentication = this.getAuthentication();
        if (bearerTokenAuthentication != null) {
            var client_pk = bearerTokenAuthentication.getTokenAttributes().get("oauth2_client_id");
            return client_pk != null
                    ? registeredClientRepository.findFirstById(client_pk.toString()).orElse(null)
                    : null;
        }
        return null;
    }

}
