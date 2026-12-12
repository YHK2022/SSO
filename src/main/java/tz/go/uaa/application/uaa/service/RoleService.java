package tz.go.uaa.application.uaa.service;



import tz.go.uaa.application.entity.Permission;
import tz.go.uaa.application.uaa.dto.PermissionDto;
import tz.go.uaa.application.uaa.dto.RoleDto;
import tz.go.uaa.application.entity.Role;
import tz.go.uaa.application.response.Response;

import java.util.List;

public interface RoleService {

    Response<Role> save(RoleDto role);

    Response<List<Role>> getRoleList();

    Response<List<PermissionDto>> getRolePermissions(String roleUid);

    Response<Role> assignPermissions(String roleUid, List<String> uidList);

    Response<Role> findRole(String uid);

    Response<Role> delete(String uid);

    Role seedDefaultRole(List<Permission> permissions);
}