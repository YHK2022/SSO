package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.RolePermission;
import tz.go.uaa.application.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

    @Transactional
    @Modifying
    @Query(value = "insert into role_permissions (role_id, permission_id) values (:roleId, :permissionId)", nativeQuery = true)
    int attachPermissionToRole(Long roleId, Long permissionId);

    @Modifying
    @Transactional
    @Query(value = "delete from role_permissions where role_id =:id", nativeQuery = true)
    void deleteAllPermissions(Long id);

}