package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.config.DBDuplicateCheck;
import tz.go.uaa.application.config.DynamicLdapRegistry;
import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.setting.dto.LdapServerDto;
import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.pagination.GenericSpecificationSearch;
import tz.go.uaa.application.pagination.PageableConfig;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.setting.repository.LdapServerRepository;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.response.ResponseUtil;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;


@RequiredArgsConstructor
@Service
@Slf4j
public class LdapServerServiceImpl implements LdapServerService {

    private final LdapServerRepository ldapServerRepository;
    private final LoggedInUserService loggedInUser;
    private final ResponseUtil responseUtil;
    private final DBDuplicateCheck duplicateCheck;
    private final GenericSpecificationSearch<LdapServer> genericSpecs;
    private final PageableConfig pageableConfig;
    private final AuditService auditService;
    private final DynamicLdapRegistry registry;

    @Override
    public Response<LdapServer> save(LdapServerDto dto) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (dto == null || dto.getName() == null || dto.getUrl() == null || dto.getUserDn() == null || dto.getUserPass() == null)
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Name, UserDn, Url, UserPass");

            LdapServer ldapServer = new LdapServer();
            boolean savingNew = dto.getUid() == null;
            if (!savingNew) {
                Optional<LdapServer> optional = ldapServerRepository.findFirstByUid(UUID.fromString(dto.getUid()));
                if (optional.isEmpty())
                    return responseUtil.notFound(MessageLabel.NOT_FOUND, MessageLabel.LDAP_SERVER);
                ldapServer = optional.get();
            }

            var url = !savingNew ? ldapServer.getUrl() : null;
            // Check for Duplicate
            Map<String, Object> uniqueFields = new HashMap<>();
            uniqueFields.put("name", dto.getName());
            uniqueFields.put("url", dto.getUrl());
            boolean duplicateFound = duplicateCheck.duplicatesUsingOrOperators(LdapServer.class.getName(), uniqueFields, savingNew ? null : ldapServer.getId());
            if (duplicateFound)
                return responseUtil.failure(ResponseCode.DUPLICATE, MessageLabel.DUPLICATE_DATA, "LDAP Server");

            ldapServer.setName(dto.getName());
            ldapServer.setRootDn(dto.getRootDn());
            ldapServer.setBaseDn(dto.getBaseDn());
            ldapServer.setUrl(dto.getUrl());
            ldapServer.setUserDn(dto.getUserDn());
            ldapServer.setUserPass(dto.getUserPass());
            ldapServer.setUserSearchBase(dto.getUserSearchBase());
            ldapServer.setUserSearchFilter(dto.getUserSearchFilter());
            ldapServer.setAnonymous(dto.getAnonymous());

            ldapServerRepository.save(ldapServer);
            var content = "%s Ldap Server details with Name %s and uid %s".formatted(savingNew ? "Creating " : "Updating ", ldapServer.getName(), ldapServer.getUid());
            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.CREATE,
                    savingNew ? "Saving Ldap Server" : "Updating Ldap Server details",
                    content
            );

            if (url != null) {
                try {
                    registry.evictAll();
                } catch (Exception ex) {
                    log.error("[LdapServerServiceImpl.save] Evicting All Cached LdapServers Operation Error!", ex);
                }
            }

            return responseUtil.success(ldapServer);
        } catch (Exception ex) {
            log.error("[LdapServerServiceImpl.save]: Exception MESSAGE: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }

    }

    @Override
    public Response<LdapServer> findByUid(String uid) {
        var loggedUser = loggedInUser.getLoggedInUser();
        if (loggedUser == null || !loggedUser.isInternalUser())
            return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

        return ldapServerRepository.findFirstByUid(Optional.ofNullable(uid).map(UUID::fromString).orElse(null))
                .map(responseUtil::success)
                .orElseGet(() -> responseUtil.notFound(MessageLabel.NOT_FOUND, MessageLabel.LDAP_SERVER));
    }

    @Override
    public Response<LdapServer> delete(String uid) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            LdapServer ldapServer = ldapServerRepository.findFirstByUid(Optional.ofNullable(uid).map(UUID::fromString).orElse(null)).orElse(null);
            if (ldapServer == null)
                return responseUtil.notFound(MessageLabel.NOT_FOUND, MessageLabel.LDAP_SERVER);

            // TODO:: Check if this ldapServer is mapped to Institution, b4 deleted
            ldapServer.setDeleted(true);
            ldapServer.setDeletedAt(LocalDateTime.now());
            ldapServer.setActive(false);
            ldapServerRepository.save(ldapServer);

            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.DELETE,
                    "Deleting Ldap Server",
                    "Deleted Ldap Server with name: %s , and uid %s".formatted(ldapServer.getName(), ldapServer.getUid())
            );

            try {
                registry.evictAll();
            } catch (Exception ex) {
                log.error("[LdapServerServiceImpl.delete] Evicting All Cached LdapServers Operation Error!", ex);
            }

            return responseUtil.success(ldapServer);
        } catch (Exception ex) {
            log.error("[LdapServerServiceImpl.delete]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Page<LdapServer>> getAll(PageableParam pageableParam) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Specification<LdapServer> combinedSpec = Specification.allOf(genericSpecs.getEqualSpecification("deleted", false));
            combinedSpec = genericSpecs.getSearchSpecification(combinedSpec, pageableParam);
            val page = ldapServerRepository.findAll(combinedSpec, pageableConfig.pageable(pageableParam));

            return responseUtil.success(page, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[LdapServerServiceImpl.getAll]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public void seedLdapServers() {
        List<LdapServer> serverList = new ArrayList<>();
        serverList.add(new LdapServer("SHARED INSTANCE- 10.1.2.100", "ldap://10.1.2.100", "dc=gov,dc=go,dc=tz",
                "dc=gov,dc=go,dc=tz", "cn=vmail,dc=gov,dc=go,dc=tz", "************************", false,
                "sAMAccountName={0}", ""));
        for (LdapServer ldapServer : serverList) {
            Optional<LdapServer> optionalLdapServer = ldapServerRepository.findFirstByUrl(ldapServer.getUrl());
            if (optionalLdapServer.isEmpty()) {
                log.info("Seeding Ldap Server Parameters => {}", ldapServer.getUrl());
                try {
                    ldapServerRepository.save(ldapServer);
                } catch (ConstraintViolationException constraintViolationException) {
                    log.warn("Seeding Ldap Server Parameters => {}", ldapServer.getUrl());
                } catch (Exception exception) {
                    log.error("Error while seeding Ldap Server Parameters => {}", ldapServer.getUrl(), exception);
                }
            }
        }
    }
}