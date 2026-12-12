package tz.go.uaa.application.config;

import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.enums.AuthenticationType;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.ResponseUtil;
import tz.go.uaa.application.setting.service.AuditService;
import tz.go.uaa.application.uaa.repository.UserAccountRepository;
import tz.go.uaa.application.uaa.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcUserDetails jdbcUserDetails;
    private final AuditService auditService;
    private final ResponseUtil responseUtil;
    private final UserAccountService userAccountService;
    private final AuthorizationProperties authorizationProp;
    private final DynamicLdapRegistry ldapRegistry;

    @Override
    public Authentication authenticate(Authentication authentication) {
        log.info("************* Authenticating user ***************");
        String name = authentication.getName();
        String password = Optional.ofNullable(authentication.getCredentials()).map(Object::toString).orElse(null);
        String message = responseUtil.getMessage(MessageLabel.INVALID_CREDENTIALS);

        if (name == null || name.isEmpty() || password == null || password.isEmpty())
            throw new UsernameNotFoundException("Please, provide Login credentials");

        // Temporary fix
        log.info("********* User email to check {} *******", authentication.getName());
        Optional<UserAccount> accountOpt = userAccountRepository.findByUsername(name);
        if (accountOpt.isEmpty())
            throw new UsernameNotFoundException(message);

        UserAccount account = accountOpt.get();
        log.info("************* Authenticating {} ***************", account.getEmail());
        if (!account.isEnabled())
            throw new UsernameNotFoundException("Account Disabled!");

        // If Account is Locked
        if (!account.isAccountNonLocked()) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lockoutTime = account.getLockoutTime() != null ? account.getLockoutTime() : LocalDateTime.now().minusDays(1);

            if (now.isBefore(lockoutTime)) {
                Long minutes = account.getLockoutTime() != null ? Math.abs(Duration.between(now, account.getLockoutTime()).toMinutes()) : null;
                message = minutes != null
                        ? responseUtil.getMessage(MessageLabel.ACCOUNT_LOCKED_WITH_TIMER, minutes > 0 ? minutes : 1)
                        : responseUtil.getMessage(MessageLabel.ACCOUNT_LOCKED);
                throw new LockedException(message);
            }
            userAccountService.resetLoginAttemptCount(account);
        }

        AuthenticationType authMethod = Optional.ofNullable(account.getInstitution()).map(Institution::getAuthenticationType).orElse(AuthenticationType.Database);

        log.info("{} attempts to login with {} ", name, authMethod.name());

        AuthResult<?> result = switch (authMethod) {
            case Database -> this.databaseAuthenticate(password, account);
            case Ldap -> this.ldapAuthenticate(password, account);
            case Both -> {
                result = this.databaseAuthenticate(password, account);
                if (result.isError())
                    result = this.ldapAuthenticate(password, account);
                yield result;
            }
        };

        if (result != null && !result.isError()) {
            log.info("Just after authentication...");
            if (account.getLoginAttemptCount() != null && account.getLoginAttemptCount() > 0 || account.getLockTime() != null)
                userAccountService.resetLoginAttemptCount(account);
            if (account.getFirstLogin() == null || !account.getFirstLogin()) {
                account.setFirstLogin(true);
                userAccountRepository.save(account);
            }

            return new UsernamePasswordAuthenticationToken(
                    User.builder().password(null)
                            .accountExpired(account.isAccountNonExpired())
                            .authorities(result.getAuthorities())
                            .accountLocked(account.isAccountNonLocked())
                            .disabled(!account.isEnabled())
                            .roles(Arrays.toString(result.getAuthorities().toArray()))
                            .credentialsExpired(account.isCredentialsNonExpired())
                            .username(account.getUsername())
                            .build(),
                    null,
                    result.getAuthorities()
            );
        }

        // Increment Login Attempts
        long attemptCount = account.getLoginAttemptCount() == null ? 0 : account.getLoginAttemptCount();
        if (account.isAccountNonLocked()) {
            int maxAttempts = authorizationProp.getConfig().getMAX_LOGIN_ATTEMPTS();
            if (attemptCount >= maxAttempts) {
                int lockDuration = authorizationProp.getConfig().getLOCKOUT_TIME_IN_MINUTES();
                userAccountService.lockUser(account, maxAttempts, lockDuration);
                message = responseUtil.getMessage(MessageLabel.ACCOUNT_LOCKED_WITH_TIMER, lockDuration);
                throw new BadCredentialsException(message);
            }
        }

        attemptCount += 1;
        userAccountRepository.incrementAttemptCount(account.getId(), (short) (attemptCount));

        String title = "User Login Attempt";
        String content = "User '%s' (ID: %s) attempted login and failed"
                .formatted(account.getUsername(), account.getId());
        auditService.saveAudit(AppModule.UAA, AuditAction.LOGIN, title, content);

        throw new BadCredentialsException(message);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }

    public AuthResult<?> databaseAuthenticate(String password, UserAccount account) {
        if (passwordEncoder.matches(password, account.getPassword()))
            return new AuthResult<>(account, "", false, jdbcUserDetails.getAuthorities(account));
        return new AuthResult<>("", "Invalid username or password", true, new ArrayList<>());
    }

    private AuthResult<?> ldapAuthenticate(String rawPassword, UserAccount userAccount) {
        try {
            LdapServer ldapServer = userAccount.getInstitution().getLdapServer();
            LdapTemplate ldapTemplate = ldapRegistry.getTemplate(ldapServer.getUrl());

            List<String> resolvedDn = new ArrayList<>();

            LdapQuery ldapQuery = LdapQueryBuilder.query()
                    .where("mail").is(userAccount.getUsername())
                    .and(query().where("objectClass").is("mailUser"))
                    .and(query().where("accountStatus").is("active"));

            boolean authenticated = ldapTemplate.authenticate(
                    ldapQuery,
                    rawPassword,
                    (ctx, _) -> {
                        try {
                            resolvedDn.add(ctx.getNameInNamespace());
                            return true;
                        } catch (Exception ignored) {
                        }
                        return false;
                    }
            );

            resolvedDn.forEach(r -> log.info("Resolved DN {}", r));
            if (!authenticated || resolvedDn.isEmpty()) {
                throw new BadCredentialsException("Invalid credentials for given username: %s".formatted(userAccount.getUsername()));
            }

            return new AuthResult<>(userAccount, "", false, jdbcUserDetails.getAuthorities(userAccount));
        } catch (Exception ex) {
            log.error("[CustomAuthenticationProvider.ldapAuthenticate] :: error", ex);
            return null;
        }
    }

}

