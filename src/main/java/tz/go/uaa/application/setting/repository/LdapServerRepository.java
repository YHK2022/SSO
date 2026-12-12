package tz.go.uaa.application.setting.repository;

import tz.go.uaa.application.entity.LdapServer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LdapServerRepository extends JpaRepository<LdapServer, Long>, JpaSpecificationExecutor<LdapServer> {

    Optional<LdapServer> findFirstByUid(UUID uid);

    List<LdapServer> findAllByActiveOrderByIdDesc(Boolean active);

    Optional<LdapServer> findFirstByUrl(String url);
}