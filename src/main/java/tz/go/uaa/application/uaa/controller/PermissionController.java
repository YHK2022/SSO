package tz.go.uaa.application.uaa.controller;

import tz.go.uaa.application.uaa.dto.GroupedPermissionDto;
import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.uaa.service.PermissionService;
import io.leangen.graphql.annotations.GraphQLArgument;
import io.leangen.graphql.annotations.GraphQLQuery;
import io.leangen.graphql.spqr.spring.annotations.GraphQLApi;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@GraphQLApi
public class PermissionController {

    private final PermissionService service;

    @PreAuthorize("hasAnyRole('ROLE_PERMISSION_VIEW', 'ROLE_USER_ROLE_MANAGE', 'ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE')")
    @GraphQLQuery(name = "getPermissions", description = "security['ROLE_PERMISSION_VIEW, ROLE_USER_ROLE_MANAGE']")
    public Response<List<Permission>> getAllPermissions() {
        return service.getPermissionList();
    }

    @PreAuthorize("hasAnyRole('ROLE_PERMISSION_VIEW', 'ROLE_USER_ROLE_MANAGE', 'ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE')")
    @GraphQLQuery(name = "getPermissionGrouped", description = "security['ROLE_VIEW, ROLE_USER_ROLE_MANAGE']")
    public Response<List<GroupedPermissionDto>> getAllPermissionGrouped() {
        return service.getAllPermissionGrouped();
    }

    @PreAuthorize("hasAnyRole('ROLE_VIEW_PERMISSION', 'ROLE_USER_ROLE_MANAGE', 'ROLE_USER_ROLE_AND_PERMISSIONS_MANAGE')")
    @GraphQLQuery(name = "findPermissionByUid", description = "security['ROLE_VIEW_PERMISSION, ROLE_USER_ROLE_MANAGE']")
    public Response<Permission> getPermission(@GraphQLArgument(name = "uid") String uid) {
        return service.getPermission(uid);
    }

}
