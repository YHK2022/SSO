package tz.go.uaa.application.setting.repository;

import tz.go.uaa.application.entity.Institution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, Long>, JpaSpecificationExecutor<Institution> {

    Optional<Institution> findFirstByUid(UUID uid);

    Optional<Institution> findByVoteCode(String voteCode);

    List<Institution> findAllByActiveOrderByIdDesc(Boolean active);

}