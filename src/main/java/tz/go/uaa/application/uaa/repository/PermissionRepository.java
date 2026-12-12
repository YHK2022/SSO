package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<Permission, Long>, JpaSpecificationExecutor<Permission> {

    Optional<Permission> findFirstByUid(UUID uuid);

    List<Permission> findAllByUidIn(List<UUID> uuidList);

    Optional<Permission> findFirstByNameIgnoreCase(String name);

}
