package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.uaa.dto.GroupedPermissionDto;
import tz.go.uaa.application.uaa.dto.PermissionDto;
import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.pagination.GenericSpecificationSearch;
import tz.go.uaa.application.uaa.repository.PermissionRepository;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.response.ResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final GenericSpecificationSearch<Permission> genericSpec;
    private final ResponseUtil responseUtil;
    private final LoggedInUserService loggedInUser;

    @Override
    public Response<Permission> savePermission(PermissionDto dto) {
        try {
            if (dto == null || dto.getUid() == null && (dto.getName() == null || dto.getDisplayName() == null))
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Name, and display name");

            boolean savingNew = dto.getUid() == null;
            Permission newData = new Permission();
            if (!savingNew) {
                Optional<Permission> optional = permissionRepository.findFirstByUid(UUID.fromString(dto.getUid()));
                if (optional.isEmpty())
                    return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Permission");
                newData = optional.get();
            }

            Optional<Permission> exists = savingNew ? permissionRepository.findFirstByNameIgnoreCase(dto.getName()) : Optional.empty();
            if (exists.isPresent())
                return responseUtil.failure(ResponseCode.DUPLICATE, MessageLabel.DUPLICATE_DATA, "Permission");

            newData.setAppModule(dto.getModule());
            newData.setName(dto.getName());
            newData.setDisplayName(dto.getDisplayName());
            permissionRepository.save(newData);

            return responseUtil.success(newData, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.savePermission]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Permission> savePermission(List<PermissionDto> permissionList) {
        permissionList.forEach(this::savePermission);
        return responseUtil.success(null, MessageLabel.SUCCESS);
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public Response<List<Permission>> getPermissionList() {
        try {
            Specification<Permission> specs = Specification.allOf(genericSpec.getEqualSpecification("deleted", false));
            specs = loggedInUser.getLoggedInUser().isInternalUser() ? specs : specs.and(genericSpec.getEqualSpecification("superAdminOnly", false));
            val permissions = permissionRepository.findAll(specs);
            return responseUtil.success(permissions, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getPermissionList]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public List<Permission> getAllPermissionList() {
        Specification<Permission> specs = Specification.allOf(genericSpec.getEqualSpecification("deleted", false));
        return permissionRepository.findAll(specs);
    }

    @Override
    public Response<Permission> getPermission(String uid) {
        try {
            val optional = permissionRepository.findFirstByUid(UUID.fromString(uid));
            return optional.map(data -> responseUtil.success(data, MessageLabel.SUCCESS))
                    .orElseGet(() -> responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Permission"));
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getPermission]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<List<GroupedPermissionDto>> getAllPermissionGrouped() {
        try {
            Specification<Permission> specs = Specification.allOf(genericSpec.getEqualSpecification("deleted", false));
            specs = loggedInUser.getLoggedInUser().isInternalUser() ? specs : specs.and(genericSpec.getEqualSpecification("superAdminOnly", false));
            List<Permission> permissionList = permissionRepository.findAll(specs);

            Set<AppModule> groups = permissionList.stream().map(Permission::getAppModule).collect(Collectors.toSet());
            List<GroupedPermissionDto> groupedPermissions = groups.stream()
                    .map(grp ->
                            new GroupedPermissionDto(
                                    grp,
                                    permissionList.stream().filter(perm -> perm.getAppModule().equals(grp)).toList()
                            )
                    ).toList();
            log.info("Grouped Permissions: {}", groupedPermissions.size());

            return responseUtil.success(groupedPermissions, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getAllPermissionGrouped]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public List<Permission> seedPermissions() {
        log.info("********** Start Seeding Permissions **********");
        List<Permission> permisionList = new ArrayList<>();
        List<Permission> savedPermissions = new ArrayList<>();
        permisionList.add(new Permission("ROLE_USER_MANAGE", "Manage User Accounts", AppModule.UAA));
        permisionList.add(new Permission("ROLE_USER_CREATE", "Create User Account", AppModule.UAA));
        permisionList.add(new Permission("ROLE_USER_VIEW", "View User Account details", AppModule.UAA));
        permisionList.add(new Permission("ROLE_USER_LIST", "List User Accounts", AppModule.UAA));
        permisionList.add(new Permission("ROLE_USER_DELETE", "Delete User Account", AppModule.UAA));

        permisionList.add(new Permission("ROLE_OAUTH2_CLIENT_LIST", "List All OAuth2 Clients", AppModule.OAUTH2_CLIENT));
        permisionList.add(new Permission("ROLE_OAUTH2_CLIENT_VIEW", "View OAuth2 Client", AppModule.OAUTH2_CLIENT));
        permisionList.add(new Permission("ROLE_OAUTH2_CLIENT_CREATE", "Create OAuth2 Client", AppModule.OAUTH2_CLIENT));
        permisionList.add(new Permission("ROLE_OAUTH2_CLIENT_GENERATE_SECRETE", "Generate OAuth2 Client Secrete", AppModule.OAUTH2_CLIENT));

        permisionList.add(new Permission("ROLE_USER_ROLE_MANAGE", "Manage Roles", AppModule.ROLE_AND_PERMISSION));
        permisionList.add(new Permission("ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE", "Assign Permissions to Role(s)", AppModule.ROLE_AND_PERMISSION));
        permisionList.add(new Permission("ROLE_USER_ROLE_DELETE", "Delete Role", AppModule.ROLE_AND_PERMISSION));
        permisionList.add(new Permission("ROLE_USER_ROLE_VIEW", "View Role", AppModule.ROLE_AND_PERMISSION));
        permisionList.add(new Permission("ROLE_PERMISSION_VIEW", "View Permission", AppModule.ROLE_AND_PERMISSION));

        permisionList.add(new Permission("ROLE_INSTITUTION_CREATE", "Create Institutions", AppModule.INSTITUTION));
        permisionList.add(new Permission("ROLE_INSTITUTION_LIST", "List All Institution", AppModule.INSTITUTION));
        permisionList.add(new Permission("ROLE_INSTITUTION_VIEW", "View Institution", AppModule.INSTITUTION));
        permisionList.add(new Permission("ROLE_INSTITUTION_DELETE", "Delete Institution", AppModule.INSTITUTION));

        permisionList.add(new Permission("ROLE_LDAP_SERVER_CREATE", "Create Ldap Servers", AppModule.LDAP_SERVER));
        permisionList.add(new Permission("ROLE_LDAP_SERVER_VIEW", "View Ldap Server", AppModule.LDAP_SERVER));
        permisionList.add(new Permission("ROLE_LDAP_SERVER_DELETE", "Delete Ldap Server", AppModule.LDAP_SERVER));

        permisionList.forEach(permission -> {
            permission = permissionRepository.findFirstByNameIgnoreCase(permission.getName()).orElse(permission);
            val perm = permissionRepository.save(permission);
            savedPermissions.add(perm);
        });
        return savedPermissions;
    }

}
