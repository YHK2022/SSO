package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.config.DBDuplicateCheck;
import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.setting.dto.InstitutionDto;
import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.entity.LdapServer;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.pagination.GenericSpecificationSearch;
import tz.go.uaa.application.pagination.PageableConfig;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.setting.repository.InstitutionRepository;
import tz.go.uaa.application.setting.repository.LdapServerRepository;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.response.ResponseUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;
    private final LdapServerRepository ldapServerRepository;
    private final LoggedInUserService loggedInUser;
    private final ResponseUtil responseUtil;
    private final DBDuplicateCheck duplicateCheck;
    private final GenericSpecificationSearch<Institution> genericSpecs;
    private final PageableConfig pageableConfig;
    private final AuditService auditService;

    @Override
    public Response<Institution> save(InstitutionDto dto) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (dto == null || dto.getName() == null || dto.getShortForm() == null || dto.getEmail() == null || dto.getVoteCode() == null)
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Name, ShortForm, Email, VoteCode");

            log.info("[Institution]:: {} Saving institution at {}", loggedUser.getEmail(), LocalDateTime.now());
            Institution institution = new Institution();
            boolean savingNew = dto.getUid() == null;
            if (!savingNew) {
                Optional<Institution> optional = institutionRepository.findFirstByUid(UUID.fromString(dto.getUid()));
                if (optional.isEmpty())
                    return responseUtil.notFound(MessageLabel.NOT_FOUND, MessageLabel.INSTITUTION);
                institution = optional.get();
            }

            Optional<LdapServer> ldapServer = dto.getLdapServerUid() != null
                    ? ldapServerRepository.findFirstByUid(UUID.fromString(dto.getLdapServerUid()))
                    : Optional.empty();
            if (dto.getLdapServerUid() != null && ldapServer.isEmpty())
                return responseUtil.notFound(MessageLabel.NOT_FOUND, MessageLabel.LDAP_SERVER);

            // Check for duplicate
            Map<String, Object> uniqueFields = new HashMap<>();
            uniqueFields.put("name", dto.getName());
            uniqueFields.put("shortForm", dto.getShortForm());
            uniqueFields.put("voteCode", dto.getVoteCode());
            ldapServer.ifPresent(server -> uniqueFields.put("ldapServer", server));
            boolean duplicateFound = duplicateCheck.duplicatesUsingOrOperators(Institution.class.getSimpleName(), uniqueFields, institution.getId() == null ? null : institution.getId());
            if (duplicateFound)
                return responseUtil.failure(ResponseCode.DUPLICATE, MessageLabel.DUPLICATE_DATA, Institution.class.getSimpleName());

            ldapServer.ifPresent(institution::setLdapServer);
            institution.setVoteCode(dto.getVoteCode());
            institution.setName(dto.getName());
            institution.setShortForm(dto.getShortForm());
            institution.setAuthenticationType(dto.getAuthenticationType());

            institutionRepository.save(institution);

            var content = "%s Institution details with Name %s and uid %s".formatted(savingNew ? "Creating " : "Updating ", institution.getName(), institution.getUid());
            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.CREATE,
                    savingNew ? "Saving Institution" : "Updating Institution details",
                    content
            );
            return responseUtil.success(institution);
        } catch (Exception ex) {
            log.error("[InstitutionServiceImpl.save]: Exception MESSAGE: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Institution> findByUid(String uid) {
        Institution institution = institutionRepository.findFirstByUid(Optional.ofNullable(uid).map(UUID::fromString).orElse(null)).orElse(null);
        return institution != null
                ? responseUtil.success(institution)
                : responseUtil.notFound(MessageLabel.NOT_FOUND, "Institution");
    }

    @Override
    @Transactional
    public Response<Institution> delete(String uid) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            log.info("[Institution]:: {} Deleting institution at {}", loggedUser.getEmail(), LocalDateTime.now());
            Optional<Institution> optional = institutionRepository.findFirstByUid(Optional.ofNullable(uid).map(UUID::fromString).orElse(null));
            if (optional.isEmpty())
                return responseUtil.notFound(MessageLabel.NOT_FOUND, "Institution");

            // TODO:: check if there is not user associated to this institution
            Institution institution = optional.get();
            institution.setDeleted(true);
            institution.setDeletedAt(LocalDateTime.now());
            institution.setActive(false);
            institutionRepository.save(institution);

            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.DELETE,
                    "Deleted Institution",
                    "Deleted Institution with name %s, and uid %s".formatted(optional.get().getName(), optional.get().getUid())
            );

            return responseUtil.success(null);
        } catch (Exception ex) {
            log.error("[InstitutionServiceImpl.delete]: Exception MESSAGE: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }

    }

    @Override
    public Response<Page<Institution>> fetchAll(PageableParam pageableParam) {
        try {
            var loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser == null || !loggedUser.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Specification<Institution> combinedSpec = Specification.allOf(genericSpecs.getEqualSpecification("deleted", false));
            combinedSpec = genericSpecs.getSearchSpecification(combinedSpec, pageableParam);
            val page = institutionRepository.findAll(combinedSpec, pageableConfig.pageable(pageableParam));

            return responseUtil.success(page, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[InstitutionServiceImpl.fetchAll]: Exception {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

}