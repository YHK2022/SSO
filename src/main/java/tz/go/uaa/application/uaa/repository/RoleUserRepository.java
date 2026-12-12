package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.Role;
import tz.go.uaa.application.entity.RoleUser;
import tz.go.uaa.application.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleUserRepository extends JpaRepository<RoleUser, Long> {

    Optional<RoleUser> findFirstByRoleAndUser(Role role, UserAccount user);
}
