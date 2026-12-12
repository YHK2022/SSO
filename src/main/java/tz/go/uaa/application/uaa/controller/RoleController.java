package tz.go.uaa.application.uaa.controller;


import tz.go.uaa.application.uaa.dto.PermissionDto;
import tz.go.uaa.application.uaa.dto.RoleDto;
import tz.go.uaa.application.entity.Role;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.uaa.service.RoleService;
import io.leangen.graphql.annotations.GraphQLArgument;
import io.leangen.graphql.annotations.GraphQLMutation;
import io.leangen.graphql.annotations.GraphQLQuery;
import io.leangen.graphql.spqr.spring.annotations.GraphQLApi;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@GraphQLApi
@RequiredArgsConstructor
public class RoleController {

    private final RoleService service;

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_MANAGE')")
    @GraphQLMutation(name = "saveRole", description = "security['ROLE_USER_ROLE_MANAGE']")
    public Response<Role> save(@GraphQLArgument(name = "roleDto") RoleDto dto) {
        return service.save(dto);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE')")
    @GraphQLMutation(name = "assignPermissions", description = "security['ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE']")
    public Response<Role> assignPermissions(@GraphQLArgument(name = "roleUid") String uid,
                                               @GraphQLArgument(name = "permissionUidList") List<String> uidList) {
        return service.assignPermissions(uid, uidList);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_DELETE', 'ROLE_USER_ROLE_MANAGE')")
    @GraphQLMutation(name = "deleteRole", description = "security['ROLE_USER_ROLE_DELETE','ROLE_USER_ROLE_MANAGE']")
    public Response<Role> deleteRole(@GraphQLArgument(name = "uid") String uid) {
        return service.delete(uid);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_VIEW', 'ROLE_USER_ROLE_MANAGE')")
    @GraphQLQuery(name = "getRoles", description = "security['ROLE_USER_ROLE_VIEW, ROLE_USER_ROLE_MANAGE']")
    public Response<List<Role>> getAllRoles() {
        return service.getRoleList();
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_VIEW', 'ROLE_USER_ROLE_MANAGE')")
    @GraphQLQuery(name = "findRoleByUid", description = "security['ROLE_USER_ROLE_VIEW, ROLE_USER_ROLE_MANAGE']")
    public Response<Role> findRoleByUid(@GraphQLArgument(name = "uid") String uid) {
        return service.findRole(uid);
    }

    @PreAuthorize("hasAnyRole('ROLE_USER_ROLE_VIEW', 'ROLE_USER_ROLE_MANAGE')")
    @GraphQLQuery(name = "getRolePermissions", description = "security['ROLE_USER_ROLE_VIEW, ROLE_USER_ROLE_MANAGE']")
    public Response<List<PermissionDto>> getRolePermissions(@GraphQLArgument(name = "uid") String uid) {
        return service.getRolePermissions(uid);
    }
}
