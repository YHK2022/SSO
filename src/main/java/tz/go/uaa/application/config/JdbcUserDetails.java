package tz.go.uaa.application.config;

import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.uaa.repository.OAuth2RegisteredClientRepository;
import tz.go.uaa.application.uaa.repository.RoleRepository;
import tz.go.uaa.application.uaa.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;


@Slf4j
@Service
@RequiredArgsConstructor
public class JdbcUserDetails implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final OAuth2RegisteredClientRepository oauth2ClientRepository;

    @Override
    public @Nullable UserAccount loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        log.info("Load by username at: {}", LocalDateTime.now());
        Optional<UserAccount> optUserAccount = userAccountRepository.findByUsername(email);
        if (optUserAccount.isEmpty())
            return null;

        UserAccount userAccount = optUserAccount.get();
        Collection<? extends GrantedAuthority> authorities = this.getAuthorities(userAccount);
        userAccount.setAuthorities(authorities);
        return userAccount;
    }

    public Collection<? extends GrantedAuthority> getAuthorities(UserAccount userAccount) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        roleRepository.fetchUserRoles(userAccount.getId())
                .forEach(role -> role.getPermissions()
                        .forEach(permission ->
                                authorities.add(
                                        new SimpleGrantedAuthority(permission.getName())
                                )
                        )
                );
        return authorities;
    }

    public Collection<GrantedAuthority> getAuthoritiesByPrincipalName(String principalName) {
        Optional<UserAccount> optUserAccount = userAccountRepository.findByUsername(principalName);
        Set<GrantedAuthority> authorities = new HashSet<>();

        // log.info("service requesting user authorities of: {}",principalName);
        if (optUserAccount.isEmpty()) {
            Optional<OAuth2RegisteredClient> clientRegistration = oauth2ClientRepository.findByClientId(principalName);
            clientRegistration.ifPresent(auth -> authorities.add(new SimpleGrantedAuthority("ROLE_TRUSTED_CLIENT")));
        } else {
            UserAccount userAccount = optUserAccount.get();
            userAccount.getRoles().forEach(role -> role.getPermissions()
                    .forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission.getName()))));
        }
        return authorities;
    }

}
