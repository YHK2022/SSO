package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.DBDuplicateCheck;
import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.uaa.dto.PermissionDto;
import tz.go.uaa.application.uaa.dto.RoleDto;
import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.entity.Role;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.pagination.GenericSpecificationSearch;
import tz.go.uaa.application.uaa.repository.PermissionRepository;
import tz.go.uaa.application.uaa.repository.RolePermissionRepository;
import tz.go.uaa.application.uaa.repository.RoleRepository;
import tz.go.uaa.application.response.MessageLabel;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.response.ResponseUtil;
import tz.go.uaa.application.setting.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final DBDuplicateCheck duplicateCheck;
    private final PermissionRepository permissionRepository;
    private final GenericSpecificationSearch<Role> genericSpec;
    private final RolePermissionRepository rolePermissionRepository;
    private final ResponseUtil responseUtil;
    private final LoggedInUserService loggedInUser;
    private final AuditService auditService;

    @Override
    public Response<Role> save(RoleDto dto) {
        try {
            val myDetails = loggedInUser.getLoggedInUser();
            if (!myDetails.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (dto == null || dto.getUid() == null && (dto.getName() == null || dto.getDisplayName() == null))
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Role Name, and display name");

            boolean savingNew = dto.getUid() == null;
            Role newData = new Role();
            if (!savingNew) {
                Optional<Role> optional = roleRepository.findFirstByUid(UUID.fromString(dto.getUid()));
                if (optional.isEmpty())
                    return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role");
                if (optional.get().isDefaultRole())
                    return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);
                newData = optional.get();
            }

            // Check duplicate
            Map<String, Object> fieldsToJoinWithOr = new HashMap<>();
            fieldsToJoinWithOr.put("name", dto.getName());
            fieldsToJoinWithOr.put("displayName", dto.getDisplayName());
            boolean duplicateFound = duplicateCheck.duplicatesUsingOrOperators("Role", fieldsToJoinWithOr, savingNew ? null : newData.getId());
            if (duplicateFound)
                return responseUtil.failure(ResponseCode.DUPLICATE, MessageLabel.DUPLICATE_DATA, "Role");

            newData.setName(dto.getName());
            newData.setDisplayName(dto.getDisplayName());
            roleRepository.save(newData);

            var content = "%s Role details with Name %s and uid %s".formatted(savingNew ? "Creating " : "Updating ", newData.getName(), newData.getUid());
            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.CREATE,
                    savingNew ? "Saving Role" : "Updating Role details",
                    content
            );

            return responseUtil.success(newData, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.save]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<List<Role>> getRoleList() {
        try {
            Specification<Role> specs = Specification.allOf(genericSpec.getEqualSpecification("deleted", false));
            specs = loggedInUser.getLoggedInUser().isInternalUser() ? specs : specs.and(genericSpec.getEqualSpecification("defaultRole", true));
            val roles = roleRepository.findAll(specs);

            return responseUtil.success(roles, MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getAllPermissionGrouped]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<List<PermissionDto>> getRolePermissions(String roleUid) {
        val optional = roleRepository.findFirstByUid(UUID.fromString(roleUid));
        if (optional.isEmpty())
            return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role");

        List<PermissionDto> permissionDtoList = this.getPermissionDtoList(optional.get().getPermissions());
        return responseUtil.success(permissionDtoList, MessageLabel.SUCCESS);
    }

    @Override
    public Response<Role> assignPermissions(String roleUid, List<String> uidList) {
        try {
            val myDetails = loggedInUser.getLoggedInUser();
            if (!myDetails.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            if (roleUid == null || uidList == null || uidList.isEmpty())
                return responseUtil.failure(ResponseCode.VALIDATION_ERROR, MessageLabel.REQUIRED_ERROR, "Role and Permissions");

            Optional<Role> optional = roleRepository.findFirstByUid(UUID.fromString(roleUid));
            if (optional.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role");

            // Remove all permissions previously assigned
            rolePermissionRepository.deleteAllPermissions(optional.get().getId());

            List<Permission> permissions = permissionRepository.findAllByUidIn(uidList.stream().map(UUID::fromString).toList())
                    .stream()
                    .filter(p -> !p.isDeleted()).toList();
            log.info("Permissions: {}", permissions.size());
            // Assign Permissions
            permissions = optional.get().isDefaultRole() ? permissions : permissions.stream().filter(p -> !p.isSuperAdminOnly()).toList();
            permissions.forEach(perm -> rolePermissionRepository.attachPermissionToRole(optional.get().getId(), perm.getId()));
            optional.get().setPermissions(permissions);

            var content = "Assigning Permission(s) to Role with Name %s and uid %s".formatted(optional.get().getName(), optional.get().getUid());
            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.CREATE,
                    "Assigning Permission(s) to Role",
                    content
            );

            return responseUtil.success(optional.get(), MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getAllPermissionGrouped]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Role> findRole(String uid) {
        try {
            val optional = roleRepository.findFirstByUid(UUID.fromString(uid));
            return optional.map(data -> responseUtil.success(data, MessageLabel.SUCCESS))
                    .orElseGet(() -> responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role"));
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getAllPermissionGrouped]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Response<Role> delete(String uid) {
        try {
            val myDetails = loggedInUser.getLoggedInUser();
            if (!myDetails.isInternalUser())
                return responseUtil.failure(ResponseCode.UNAUTHORIZED, MessageLabel.UNAUTHORISED);

            Optional<Role> optional = roleRepository.findFirstByUid(UUID.fromString(uid));
            if (optional.isEmpty())
                return responseUtil.notFound(MessageLabel.DATA_NOT_FOUND, "Role");

            if (!roleRepository.checkIfUsed(optional.get().getId()).isEmpty())
                return responseUtil.failure(ResponseCode.DATA_IN_USE, MessageLabel.DATA_ALREADY_USED, "Role");

            var content = "Deleted Role details with Name %s and uid %s".formatted(optional.get().getName(), optional.get().getUid());
            optional.get().setDeletedBy(myDetails.getId());
            roleRepository.delete(optional.get());

            auditService.saveAudit(
                    AppModule.UAA,
                    AuditAction.CREATE,
                    "Delete Role",
                    content
            );

            return responseUtil.success(optional.get(), MessageLabel.SUCCESS);
        } catch (Exception ex) {
            log.error("[PermissionServiceImpl.getAllPermissionGrouped]: Exception: {}", ex.getMessage(), ex);
            return responseUtil.exception();
        }
    }

    @Override
    public Role seedDefaultRole(List<Permission> permissions) {
        Role role = roleRepository.findFirstByName("SUPER_ADMIN").orElse(new Role());
        role.setName("SUPER_ADMIN");
        role.setDisplayName("SUPER ADMIN");
        role.setDefaultRole(true);
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    private List<PermissionDto> getPermissionDtoList(List<Permission> permissionList) {
        List<PermissionDto> permissionDtoList = new ArrayList<>();
        permissionList.stream().map((permissionRole) -> {
            PermissionDto permissionDto = new PermissionDto();
            BeanUtils.copyProperties(permissionRole, permissionDto);
            return permissionDto;
        }).forEachOrdered(permissionDtoList::add);
        return permissionDtoList;
    }
}
