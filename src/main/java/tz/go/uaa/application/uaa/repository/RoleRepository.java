package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, Long>, JpaSpecificationExecutor<Role> {

    Optional<Role> findFirstByUid(UUID uid);

    List<Role> findAllByUidIn(List<UUID> uidList);

    List<Role> findAllByIdIn(List<Long> idList);

    List<Role> findAllByDefaultRoleTrue();

    Optional<Role> findFirstByName(String name);

    @Query(value = """
            SELECT DISTINCT rus.role_id FROM role_users rus WHERE rus.role_id =:roleId
            UNION ALL
            SELECT DISTINCT rp.role_id FROM role_permissions rp WHERE rp.role_id =:roleId;
            """, nativeQuery = true)
    List<Long> checkIfUsed(Long roleId);

    @Query(value = """
            SELECT rl.* FROM role_users rus
                JOIN roles rl ON rus.role_id = rl.id
            WHERE rus.user_id =:userId;
            """, nativeQuery = true)
    List<Role> fetchUserRoles(Long userId);

    @Modifying
    @Transactional
    @Query(value = "delete from role_users where user_id=:userId and role_id IN (:roleIds)", nativeQuery = true)
    void deleteAllRoleUsers(Long userId, List<Long> roleIds);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO role_users(user_id, role_id) VALUES (:userId, :roleId) ON CONFLICT (role_id, user_id) DO NOTHING;", nativeQuery = true)
    int attachRoleToUser(Long userId, Long roleId);

}
