package tz.go.uaa.application.uaa.service;


import tz.go.uaa.application.uaa.dto.GroupedPermissionDto;
import tz.go.uaa.application.uaa.dto.PermissionDto;
import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.response.Response;

import java.util.List;

public interface PermissionService {

    Response<Permission> savePermission(PermissionDto permissionDto);

    Response<Permission> savePermission(List<PermissionDto> permissionList);

    List<Permission> getAllPermissions();

    Response<List<Permission>> getPermissionList();

    List<Permission> getAllPermissionList();

    Response<Permission> getPermission(String uid);

    Response<List<GroupedPermissionDto>> getAllPermissionGrouped();

    List<Permission> seedPermissions();
}
