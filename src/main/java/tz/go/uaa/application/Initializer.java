package tz.go.uaa.application;


import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.enums.AuthenticationType;
import tz.go.uaa.application.setting.repository.InstitutionRepository;
import tz.go.uaa.application.setting.repository.LdapServerRepository;
import tz.go.uaa.application.setting.service.LdapServerService;
import tz.go.uaa.application.uaa.repository.UserAccountRepository;
import tz.go.uaa.application.uaa.service.Oauth2ClientService;
import tz.go.uaa.application.uaa.service.PermissionService;
import tz.go.uaa.application.uaa.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class Initializer implements ApplicationRunner {


    @Qualifier("passwordEncoder")
    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userAccountRepository;
    private final Oauth2ClientService oauth2ClientService;
    private final LdapServerRepository ldapServerRepository;
    private final LdapServerService ldapServerService;
    private final InstitutionRepository institutionRepository;
    private final RoleService roleService;
    private final PermissionService permissionService;

    @Override
    @Transactional
    public void run(@NonNull ApplicationArguments args) {
        log.info("************** UPG Auth Service Initializing ****************");
        try {
            List<Permission> savedPermissions = permissionService.seedPermissions();
            val saved = roleService.seedDefaultRole(savedPermissions);

            // Seed LdapServes
            ldapServerService.seedLdapServers();

            // Seed default Institution
            Institution institution = Institution.builder()
                    .name("National Sports Council")
                    .email("info@nationalsportscouncil.go.tz")
                    .defaultInstitution(true)
                    .authenticationType(AuthenticationType.Both)
                    .shortForm("NSC")
                    .voteCode("TR97")
                    .ldapServer(ldapServerRepository.findFirstByUrl("ldap://10.1.2.100").orElse(null))
                    .build();
            institution = institutionRepository.findByVoteCode("TR97").orElse(institution);
            institutionRepository.save(institution);

            // Seed default user
            UserAccount userAccount = UserAccount.builder()
                    .email("admin@nationalsportscouncil.go.tz")
                    .password(passwordEncoder.encode("password"))
                    .firstName("super")
                    .lastName("admin")
                    .username("admin@nationalsportscouncil.go.tz")
                    .phoneNumber("255735000000")
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .roles(List.of(saved))
                    .build();
            userAccount = userAccountRepository.findFirstByEmailIgnoreCase(userAccount.getEmail()).orElse(userAccount);
            userAccountRepository.save(userAccount);

            // Seed Oauth2.0 Clients
            oauth2ClientService.seedDefaultRegisteredOauth2Clients();

        } catch (Exception ex) {
            log.error("[Initializer.run] Operation Error!", ex);
        }
    }
}
