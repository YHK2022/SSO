package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.AuthorizationProperties;
import tz.go.uaa.application.config.DBDuplicateCheck;
import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.config.loggedUser.LoggedUserDetails;
import tz.go.uaa.application.entity.*;
import tz.go.uaa.application.entity.*;
import tz.go.uaa.application.enums.AccountVerificationType;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.enums.AuthenticationType;
import tz.go.uaa.application.uaa.dto.ForgotPasswordRequest;
import tz.go.uaa.application.uaa.dto.ResetPasswordRequest;
import tz.go.uaa.application.uaa.dto.UpdatePasswordRequest;
import tz.go.uaa.application.uaa.dto.UserAccountDto;
import tz.go.uaa.application.enums.*;
import tz.go.uaa.application.pagination.GenericSpecificationSearch;
import tz.go.uaa.application.pagination.PageableConfig;
import tz.go.uaa.application.pagination.PageableParam;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.response.ResponseUtil;
import tz.go.uaa.application.setting.repository.InstitutionRepository;
import tz.go.uaa.application.setting.service.AuditService;
import tz.go.uaa.application.uaa.repository.AccountVerificationRepository;
import tz.go.uaa.application.uaa.repository.RoleRepository;
import tz.go.uaa.application.uaa.repository.RoleUserRepository;
import tz.go.uaa.application.uaa.repository.UserAccountRepository;
import tz.go.uaa.application.utils.MessageTemplates;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserAccountServiceImpl implements UserAccountService {

    private final AccountVerificationRepository accountVerificationRepository;
    @Value("${front-end.url}")
    private String frontendUrl;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final ResponseUtil responseUtil;
    private final LoggedInUserService loggedInUser;
    private final GenericSpecificationSearch<UserAccount> genericSpecs;
    private final PageableConfig pageableConfig;
    private final InstitutionRepository institutionRepository;
    private final AuditService auditService;
    private final DBDuplicateCheck duplicateCheck;
    private final RoleUserRepository roleUserRepository;
    private final AuthorizationProperties authorizationProps;

    @Override
    public Response<UserAccount> createUserAccount(UserAccountDto dto) {
        try {
            if (!loggedInUser.getLoggedInUser().isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (dto == null || dto.getUid() == null && (dto.getFirstName() == null || dto.getLastName() == null || dto.getEmail() == null
                    || dto.getInstitutionUid() == null))
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Names, userType, email and Institution");

            boolean savingNew = dto.getUid() == null;
            UserAccount newData = new UserAccount();
            if (!savingNew) {
                Optional<UserAccount> optional = userAccountRepository.findFirstByUid(UUID.fromString(dto.getUid()));
                if (optional.isEmpty())
                    return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "UserAccount");
                newData = optional.get();
            }

            Optional<Institution> institution = dto.getInstitutionUid() != null ? institutionRepository.findFirstByUid(UUID.fromString(dto.getInstitutionUid())) : Optional.empty();
            if (dto.getInstitutionUid() != null && institution.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Institution");

            // Check duplicate
            Map<String, Object> fieldsToJoinWithOr = new HashMap<>();
            fieldsToJoinWithOr.put("email", dto.getEmail());
            fieldsToJoinWithOr.put("phoneNumber", dto.getPhoneNumber());
            fieldsToJoinWithOr.put("userType", dto.getPhoneNumber());
            boolean duplicateFound = duplicateCheck.duplicatesUsingOrOperators(UserAccount.class.getName(), fieldsToJoinWithOr, savingNew ? null : newData.getId());
            if (duplicateFound)
                return responseUtil.failure(ResponseCode.DUPLICATE, MessageLabel.DUPLICATE_DATA, "UserAccount");

            newData.setFirstName(dto.getFirstName());
            newData.setLastName(dto.getLastName());
            Optional.ofNullable(dto.getMiddleName()).ifPresent(newData::setMiddleName);
            newData.setPhoneNumber(dto.getPhoneNumber());
            newData.setEmail(dto.getEmail());
            newData.setUsername(dto.getEmail());
            if (savingNew)
                newData.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            newData.setInternalUser(dto.isInternalUser());
            institution.ifPresent(newData::setInstitution);

            var authType = institution.map(Institution::getAuthenticationType).orElse(AuthenticationType.Database);
            var userInstUsingLdap = authType.equals(AuthenticationType.Ldap);
            if (savingNew && !userInstUsingLdap)
                newData.setActive(false);

            userAccountRepository.save(newData);

            // Check if user edited from Default Inst. to another institution, remove default SUPER_ADMIN role if assigned
            boolean removeSuperAdminRole = newData.getInstitution() != null && !newData.getInstitution().isDefaultInstitution()
                    && newData.getRoles() != null && newData.getRoles().stream().anyMatch(r -> r.isDefaultRole() && r.getName().equals("SUPER_ADMIN"));
            if (removeSuperAdminRole)
                this.removeSuperAdminRoleForNonDefaultInstUsers(newData);

            // Audit
            auditService.saveAudit(
                    AppModule.UAA,
                    savingNew ? AuditAction.CREATE : AuditAction.UPDATE,
                    savingNew ? "Create User Account" : "Update User Account",
                    ("User Account with email: %s, and fullName: %s").formatted(newData.getEmail(), newData.getFullName())
            );

            // Notify a user his/her account created
            if (savingNew)
                this.sendNotificationForNewCreatedUser(newData, userInstUsingLdap);

            return responseUtil.success(newData, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.createUserAccount] :: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Page<UserAccount>> fetchAll(String institutionUid, PageableParam pageableParam) {
        try {
            LoggedUserDetails loggedUser = loggedInUser.getLoggedInUser();
            if (loggedUser.getUserAccount() == null || loggedUser.getUserAccount().getInstitution() == null)
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Specification<UserAccount> combinedSpec = Specification.allOf(genericSpecs.getEqualSpecification("deleted", false));
            Optional<Institution> institution = loggedUser.isInternalUser() && institutionUid != null
                    ? Optional.ofNullable(loggedUser.getUserAccount().getInstitution())
                    : Optional.empty();
            institution = loggedUser.isInternalUser() ? institution : institutionRepository.findById(loggedUser.getInstitutionId());

            combinedSpec = institution.isPresent() ? combinedSpec.and(genericSpecs.getEqualSpecification("institution", institution.get())) : combinedSpec;
            combinedSpec = genericSpecs.getSearchSpecification(combinedSpec, pageableParam);

            val page = userAccountRepository.findAll(combinedSpec, pageableConfig.pageable(pageableParam));
            return responseUtil.success(page, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.fetchAll] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<UserAccount> findUserAccount(String uid) {
        try {
            Optional<UserAccount> optional = userAccountRepository.findFirstByUid(UUID.fromString(uid));
            return optional.isPresent()
                    ? responseUtil.success(optional.get(), MessageLabel.SUCCESS)
                    : responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "User");
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.findUserAccount] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<UserAccount> assignRoleToUser(String userUid, List<String> roleUids) {
        try {
            LoggedUserDetails myDetails = loggedInUser.getLoggedInUser();
            if (myDetails == null || !myDetails.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (myDetails.getUid().toString().equals(userUid))
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.OPERATION_NOT_ALLOWED_FOR_YOUR_OWN_ACCOUNT);

            log.info("[assignRoleToUser] :: userUid={}, roleUids={}, UUID={}", userUid, roleUids, roleUids.stream().map(UUID::fromString).toList());
            Optional<UserAccount> userAccount = userAccountRepository.findFirstByUid(UUID.fromString(userUid));
            if (userAccount.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "User");

            List<Role> roles = roleRepository.findAllByUidIn(roleUids.stream().map(UUID::fromString).toList());
            if (roles.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role(s)");

            List<Role> existingRoles = userAccount.get().getRoles();
            List<Long> removedRolesIds = new ArrayList<>();
            existingRoles.forEach(existRole -> {
                if (!roles.stream().map(Role::getId).toList().contains(existRole.getId()))
                    removedRolesIds.add(existRole.getId());
            });

            log.info("Roles to add {}, RoleIds to remove {}", roles.size(), removedRolesIds);
            if (!removedRolesIds.isEmpty()) {
                roleRepository.deleteAllRoleUsers(userAccount.get().getId(), removedRolesIds);
                existingRoles = existingRoles.stream().filter(r -> !removedRolesIds.contains(r.getId())).toList();
            }

            boolean atLeastOneRoleAssigned = false;
            List<Role> newAddedRoles = new ArrayList<>();
            for (Role role : roles) {
                boolean notAllowed = role.isDefaultRole() && !userAccount.get().getInstitution().isDefaultInstitution();
                if (notAllowed) {
                    log.error("[Assign role] assigning Role {} to user {}, failed, operation not permitted", role.getName(), userAccount.get().getFullName());
                    //return responseUtil.failure(ResponseCode.OPERATION_NOT_ALLOWED, MessageLabel.OPERATION_NOT_ALLOWED);
                    continue;
                }

                if (userAccount.get().getRoles().stream().anyMatch(r -> r.getId().equals(role.getId()))) {
                    atLeastOneRoleAssigned = true;
                    continue;
                }

                RoleUser roleUser = roleUserRepository.findFirstByRoleAndUser(role, userAccount.get()).orElse(new RoleUser());
                roleUser.setId(new RoleUserId(role.getId(), userAccount.get().getId()));
                roleUser.setRole(role);
                roleUser.setUser(userAccount.get());
                roleUserRepository.save(roleUser);
                log.info("[assignRoleToUser]:: user={}, and role={}, adding roles {}", userAccount.get().getId(), role.getId(), true);
                atLeastOneRoleAssigned = true;
                newAddedRoles.add(role);
                // Audit
                auditService.saveAudit(
                        AppModule.UAA,
                        AuditAction.ASSIGN_ROLE,
                        "Assign Role to User",
                        ("Assigned Role with Name: %s to user : %s with Email: %s").formatted(role.getName(), userAccount.get().getFullName(), userAccount.get().getEmail())
                );
            }
            newAddedRoles.addAll(existingRoles);
            userAccount.get().setRoles(newAddedRoles);
            return atLeastOneRoleAssigned
                    ? responseUtil.success(userAccount.get(), MessageLabel.SUCCESS)
                    : responseUtil.failure(ResponseCode.OPERATION_NOT_ALLOWED, MessageLabel.OPERATION_NOT_ALLOWED);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<UserAccount> delete(String uid) {
        try {
            if (!loggedInUser.getLoggedInUser().isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            /**
             // Audit
             auditService.saveAudit(AppModule.UAA, AuditAction.DELETE, "Deleted User",
             ("Deleted User with Name: %s and Email: %s").formatted(userAccount.get().getFullName(), userAccount.get().getEmail())
             );
             */
            return responseUtil.failure(ResponseCode.OPERATION_NOT_ALLOWED, MessageLabel.OPERATION_NOT_ALLOWED);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return userAccountRepository.findByUsername(username);
    }

    @Override
    public void updatePassword(UserAccount userAccount, String newRawPassword) {
        // Audit
        auditService.saveAudit(
                AppModule.UAA,
                AuditAction.CHANGE_PASSWORD,
                "User Password Changed",
                ("User Password Changed: user with Name: %s and Email: %s").formatted(userAccount.getFullName(), userAccount.getEmail())
        );
        userAccount.setPassword(passwordEncoder.encode(newRawPassword));
        userAccountRepository.save(userAccount);
    }

    @Override
    public boolean changePassword(String username, String oldRawPassword, String newRawPassword) {
        Optional<UserAccount> UserAccountOptional = findByUsername(username);
        if (UserAccountOptional.isEmpty()) {
            return false; // UserAccount not found
        }
        UserAccount UserAccount = UserAccountOptional.get();
        if (passwordEncoder.matches(oldRawPassword, UserAccount.getPassword())) {
            updatePassword(UserAccount, newRawPassword);
            return true;
        }
        return false; // Old password does not match
    }

    @Override
    public Response<UserAccount> getMyDetails() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = "";
            if (auth != null)
                username = auth.getName();
            Optional<UserAccount> userAccount = userAccountRepository.findFirstByUsername(username);

            return userAccount.isPresent()
                    ? responseUtil.success(userAccount.get(), MessageLabel.SUCCESS)
                    : responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "User");
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public void lockUser(UserAccount userAccount, int maxAttempts, int lockDurationMinutes) {
        userAccountRepository.lockUserAccount(userAccount.getId(), maxAttempts, LocalDateTime.now().plusMinutes(lockDurationMinutes));

        String message = MessageTemplates.accountLocked;
        message = message.replaceAll("\\$fullName", userAccount.getFullName() != null ? userAccount.getFullName() : userAccount.getEmail());
        message = message.replaceAll("\\$email", userAccount.getEmail());
        message = message.replaceAll("\\$lockTime", String.valueOf(lockDurationMinutes));
        /**
        RabbitMessageDto messageDto = new RabbitMessageDto(
                MessageType.EMAIL,
                UUID.randomUUID().toString(),
                userAccount.getEmail(),
                MessageTemplates.accountLockedSubject,
                message
        );
        notificationApi.sendNotificationAndForget(messageDto);
        **/

        // Audit
        auditService.saveAudit(
                AppModule.UAA,
                AuditAction.LOCK_USER,
                "Lock user",
                ("Locked user with Name: %s, and Email: %s").formatted(userAccount.getFullName(), userAccount.getEmail())
        );
    }

    @Override
    public void resetLoginAttemptCount(UserAccount user) {
        userAccountRepository.resetLoginAttemptCount(user.getId(), (short) 0);
        // Audit
        auditService.saveAudit(
                AppModule.UAA,
                AuditAction.UNLOCK_USER,
                "Unlocking User, reset login attempt count",
                ("User unlocked and Login attempts reset, user with Name: %s,and Email: %s").formatted(user.getFullName(), user.getEmail())
        );
    }

    @Override
    public Response<Boolean> changeMyPassword(UpdatePasswordRequest dto) {
        try {
            LoggedUserDetails myDetails = loggedInUser.getLoggedInUser();
            if (myDetails == null || !myDetails.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (dto == null || dto.getOldPassword() == null || dto.getNewPassword() == null)
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Old Password and New Password");

            Optional<UserAccount> userAccount = userAccountRepository.findFirstByUid(loggedInUser.getLoggedInUser().getUid());
            if (userAccount.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "User");
            if (!passwordEncoder.matches(dto.getOldPassword(), userAccount.get().getPassword()))
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.WRONG_OLD_PASSWORD);
            if (passwordPolicyFailed(dto.getNewPassword()))
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.WEAK_PASSWORD);

            boolean changePass = this.changePassword(userAccount.get().getUsername(), dto.getOldPassword(), dto.getNewPassword());

            if (changePass) {
                String message = MessageTemplates.accountPasswordChangedMessage;
                message = message.replaceAll("\\$fullName", userAccount.get().getFullName() != null ? userAccount.get().getFullName() : userAccount.get().getEmail());
                /**
                RabbitMessageDto messageDto = new RabbitMessageDto(
                        MessageType.EMAIL,
                        UUID.randomUUID().toString(),
                        loggedInUser.getUsername(),
                        MessageTemplates.accountPasswordChangedSubject,
                        message
                );
                notificationApi.sendNotificationAndForget(messageDto);
                **/
            }
            return changePass
                    ? responseUtil.success(true, MessageLabel.SUCCESS)
                    : responseUtil.failure(ResponseCode.FAILURE, MessageLabel.FAILED);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<UserAccount> lockUnlockUser(String userUid) {
        try {
            if (!loggedInUser.getLoggedInUser().isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Optional<UserAccount> optional = userAccountRepository.findFirstByUid(UUID.fromString(userUid));
            if (optional.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "User");

            boolean accountUnLocked = optional.get().isAccountNonLocked();
            if (accountUnLocked) {
                int lockDuration = authorizationProps.getConfig().getLOCKOUT_TIME_IN_MINUTES();
                LocalDateTime lockoutTime = LocalDateTime.now().plusMinutes(lockDuration);
                userAccountRepository.lockUserAccount(optional.get().getId(), authorizationProps.getConfig().getMAX_LOGIN_ATTEMPTS(), lockoutTime);
            } else {
                userAccountRepository.resetLoginAttemptCount(optional.get().getId(), (short) 0);
            }

            boolean ldapUser = optional.get().getInstitution().getAuthenticationType() != null
                    && optional.get().getInstitution().getAuthenticationType().equals(AuthenticationType.Database);

            String message = accountUnLocked
                    ? MessageTemplates.adminLockUserAccount
                    : ldapUser ? MessageTemplates.adminUnLockGmsUserAccount : MessageTemplates.adminUnLockNonGmsUserAccount;
            message = message.replaceAll("\\$fullName", optional.get().getFullName() != null ? optional.get().getFullName() : optional.get().getEmail());
            message = message.replaceAll("\\$email", optional.get().getEmail());
            message = message.replaceAll("\\$loginURL", frontendUrl);
            /**
            RabbitMessageDto messageDto = new RabbitMessageDto(
                    MessageType.EMAIL,
                    UUID.randomUUID().toString(),
                    optional.get().getEmail(),
                    accountUnLocked ? MessageTemplates.adminLockUserAccountSubject : MessageTemplates.adminUnLockUserAccountSubject,
                    message
            );
            notificationApi.sendNotificationAndForget(messageDto);
            **/

            // Audit
            auditService.saveAudit(
                    AppModule.UAA,
                    accountUnLocked ? AuditAction.LOCK_USER : AuditAction.UNLOCK_USER,
                    accountUnLocked ? "Locking User Account" : "Un-Locking User Account",
                    ("User Account with Name: %s and Email: %s").formatted(optional.get().getFullName(), optional.get().getEmail())
            );

            return responseUtil.success(optional.get(), MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<UserAccount> activateDeactivateUser(String userUid) {
        try {
            if (!loggedInUser.getLoggedInUser().isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Optional<UserAccount> optional = userAccountRepository.findFirstByUid(UUID.fromString(userUid));
            if (optional.isEmpty())
                return responseUtil.failure(ResponseCode.NO_RECORD_FOUND, MessageLabel.DATA_NOT_FOUND, "User");

            optional.get().setActive(!optional.get().isActive());
            userAccountRepository.save(optional.get());

            // Audit
            auditService.saveAudit(
                    AppModule.UAA,
                    optional.get().isActive() ? AuditAction.ACTIVATE : AuditAction.DEACTIVATE,
                    optional.get().isActive() ? "Activated User Account" : "Deactivated User Account",
                    ("User Account with Name: %s and Email: %s").formatted(optional.get().getFullName(), optional.get().getEmail())
            );

            return responseUtil.success(optional.get(), MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[UserAccountServiceImpl.assignRoleToUser] :: Error {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<String> forgotPasswordRequest(ForgotPasswordRequest request) {
        log.info("Forgot Password Request: {} at {}", request.getEmail(), LocalDateTime.now());
        Optional<UserAccount> user = findByUsername(request.getEmail());
        if (user.isEmpty())
            return responseUtil.failure(ResponseCode.FAILURE, MessageLabel.FAILED);

        boolean userUsingLdap = user.get().getInstitution() != null && user.get().getInstitution().getAuthenticationType() != null
                && user.get().getInstitution().getAuthenticationType().equals(AuthenticationType.Ldap);
        // Notify a user to use GMS Credentials, and that password reset is not supported for GMS Users
        if (userUsingLdap)
            return this.notifyResetPasswordNotSupportedForGMSUsers(user.get());

        if (!user.get().isAccountNonLocked() || !user.get().isActive())
            return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.PASS_FAILED_ACCOUNT_INACTIVE_OR_LOCKED);

        LocalDateTime now = LocalDateTime.now();
        AccountVerification verification;
        var passwordResetTokenExpireMinutes = authorizationProps.getConfig().getPASSWORD_RESET_LIFESPAN_IN_HOURS() * 60;
        Optional<AccountVerification> optional = accountVerificationRepository.findTokenByUserAndNotExpired(user.get().getId(), now, AccountVerificationType.PASSWORD_RESET.name());
        verification = optional.orElse(
                new AccountVerification(
                        true,
                        user.get(),
                        AccountVerificationType.PASSWORD_RESET,
                        passwordResetTokenExpireMinutes
                )
        );

        if (optional.isEmpty())
            return responseUtil.failure(ResponseCode.FAILURE, MessageLabel.FAILED);

        accountVerificationRepository.save(verification);

        String resetPassUrlSegment = "reset-password?activation=false&token=" + verification.getToken();
        // Handle also for public portal-users
        var frontEndUrlMod = frontendUrl;
        String resetUrl = frontEndUrlMod.endsWith("/")
                ? frontEndUrlMod + resetPassUrlSegment
                : frontEndUrlMod + "/" + resetPassUrlSegment;

        String minutes = String.valueOf(passwordResetTokenExpireMinutes);
        if (Integer.parseInt(minutes) <= 60)
            minutes = minutes + " minutes";
        else {
            int minutes0 = Integer.parseInt(minutes) % 60;
            int hours = (Integer.parseInt(minutes) / 60);
            minutes = hours + (hours == 1 ? " hour " : " hours ") + (minutes0 <= 0 ? "" : " and " + minutes0 + (minutes0 == 1 ? " minute" : " minutes"));
        }
        String message = MessageTemplates.accountPasswordResetMessage;
        message = message.replaceAll("\\$fullName", user.get().getFullName() != null ? user.get().getFullName() : user.get().getEmail());
        message = message.replaceAll("\\$email", user.get().getEmail());
        message = message.replaceAll("\\$passwordReset", resetUrl);
        message = message.replaceAll("\\$resetLinkExpireTime", minutes);
        /**
         RabbitMessageDto messageDto = new RabbitMessageDto(
         MessageType.EMAIL,
         UUID.randomUUID().toString(),
         user.get().getEmail(),
         MessageTemplates.accountPasswordResetSubject,
         message
         );
         notificationApi.sendNotificationAndForget(messageDto);
         **/
        return responseUtil.success(null, MessageLabel.SUCCESS);
    }

    @Override
    public Response<Boolean> resetPassword(ResetPasswordRequest request) {

        val resetToken = accountVerificationRepository.findFirstByToken(request.getToken());
        if (resetToken.isEmpty() || resetToken.get().getTokenUsed() || resetToken.get().getExpiredAt().isAfter(LocalDateTime.now()))
            return responseUtil.failure(ResponseCode.FAILURE, MessageLabel.INVALID_TOKEN, "password reset");

        Optional<UserAccount> userAccount = userAccountRepository.findFirstByUsername(resetToken.get().getEmail());
        if (userAccount.isEmpty())
            return responseUtil.failure(ResponseCode.FAILURE, MessageLabel.FAILED);

        if (passwordPolicyFailed(request.getNewPassword()))
            return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.WEAK_PASSWORD);

        this.updatePassword(userAccount.get(), request.getNewPassword());
        // Activate user
        if (userAccount.get().getFirstLogin() == null || !userAccount.get().getFirstLogin()) {
            userAccount.get().setActive(true);
            userAccountRepository.save(userAccount.get());
        }

        resetToken.get().setTokenUsed(true);
        resetToken.get().setExpiredAt(LocalDateTime.now());
        accountVerificationRepository.save(resetToken.get());

        String message = MessageTemplates.accountPasswordResetSuccessMessage;
        message = message.replaceAll("\\$fullName", userAccount.get().getFullName() != null ? userAccount.get().getFullName() : userAccount.get().getEmail());
        /**
        RabbitMessageDto messageDto = new RabbitMessageDto(
                MessageType.EMAIL,
                UUID.randomUUID().toString(),
                userAccount.get().getEmail(),
                MessageTemplates.accountPasswordResetSuccessSubject,
                message
        );
        notificationApi.sendNotificationAndForget(messageDto);
        **/

        return responseUtil.success(true, MessageLabel.SUCCESS);
    }


    private void sendNotificationForNewCreatedUser(UserAccount userAccount, boolean userInstUsingLdap) {
        String message = userInstUsingLdap ? MessageTemplates.gmsUserAccountCreationEmail : MessageTemplates.nonGmsUserAccountCreationEmail;
        message = message.replaceAll("\\$fullName", userAccount.getFullName() != null ? userAccount.getFullName() : userAccount.getEmail());
        message = message.replaceAll("\\$email", userAccount.getEmail());
        message = message.replaceAll("\\$loginURL", frontendUrl);
        if (!userInstUsingLdap) {
            LocalDateTime now = LocalDateTime.now();
            AccountVerification verification;
            var passwordResetTokenExpireMinutes = authorizationProps.getConfig().getPASSWORD_RESET_LIFESPAN_IN_HOURS() * 60;
            Optional<AccountVerification> optional = accountVerificationRepository.findTokenByUserAndNotExpired(userAccount.getId(), now, AccountVerificationType.PASSWORD_RESET.name());
            verification = optional.orElse(
                    new AccountVerification(
                            true,
                            userAccount,
                            AccountVerificationType.PASSWORD_RESET,
                            passwordResetTokenExpireMinutes
                    )
            );
            if (optional.isEmpty())
                return;

            accountVerificationRepository.save(verification);
            String activateUrlSegment = "reset-password?activation=true&token=" + verification.getToken();
            String activateAccountLink = frontendUrl.endsWith("/")
                    ? frontendUrl + activateUrlSegment
                    : frontendUrl + "/" + activateUrlSegment;
            message = message.replaceAll("\\$resetLink", activateAccountLink);
        }

        /**
        RabbitMessageDto messageDto = new RabbitMessageDto(
                MessageType.EMAIL,
                UUID.randomUUID().toString(),
                userAccount.getEmail(),
                MessageTemplates.accountCreationEmailSubject,
                message
        );
        notificationApi.sendNotificationAndForget(messageDto);
        // SMS also
        if (userAccount.getPhoneNumber() != null && mgovsms.getMgovsms().isEnableSms()) {
            message = MessageTemplates.accountCreationSMS;
            message = message.replaceAll("\\$fullName", userAccount.getFullName() != null ? userAccount.getFullName() : userAccount.getEmail());
            message = message.replaceAll("\\$email", userAccount.getEmail());
            messageDto.setMessageId(UUID.randomUUID().toString());
            messageDto.setRecipient(userAccount.getPhoneNumber());
            messageDto.setType(MessageType.SMS);
            messageDto.setPayload(message);
            notificationApi.sendNotification(messageDto);
        }
        **/
    }

    private Response<String> notifyResetPasswordNotSupportedForGMSUsers(UserAccount userAccount) {
        String message = MessageTemplates.accountPasswordResetNotSupportedMessage;
        message = message.replaceAll("\\$fullName", userAccount.getFullName() != null ? userAccount.getFullName() : userAccount.getEmail());
        message = message.replaceAll("\\$email", userAccount.getEmail());
        /**
        RabbitMessageDto messageDto = new RabbitMessageDto(
                MessageType.EMAIL,
                UUID.randomUUID().toString(),
                userAccount.getEmail(),
                MessageTemplates.accountPasswordResetSubject,
                message
        );
        notificationApi.sendNotificationAndForget(messageDto);
        **/
        return responseUtil.success(MessageLabel.SUCCESS, MessageLabel.SUCCESS);
    }

    private boolean passwordPolicyFailed(String password) {
        return this.weakPassword(password);
    }

    private void removeSuperAdminRoleForNonDefaultInstUsers(UserAccount userAccount) {
        List<Long> superAdminRole = userAccount.getRoles().stream()
                .filter(r -> r.isDefaultRole() && r.getName().equals("SUPER_ADMIN"))
                .map(Role::getId).toList();

        if (superAdminRole.isEmpty())
            return;
        roleRepository.deleteAllRoleUsers(userAccount.getId(), superAdminRole);
    }

    public boolean weakPassword(String password) {
        return password == null
                || password.length() < 8
                || !password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!()_\\-{}\\[\\]:;\"'<>,.?/]).{8,}$");
    }

}
