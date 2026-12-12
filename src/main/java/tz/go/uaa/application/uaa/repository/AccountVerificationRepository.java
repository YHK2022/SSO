package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.AccountVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountVerificationRepository extends JpaRepository<AccountVerification, Long>, JpaSpecificationExecutor<AccountVerification> {

    Optional<AccountVerification> findByUid(UUID uid);

    Optional<AccountVerification> findFirstByToken(String token);

    @Query(value = """
        SELECT * FROM account_verifications WHERE user_id=?1 AND expired_at >= cast(?2 as timestamp)
            AND otp IS NOT NULL ORDER BY id DESC LIMIT 1;
        """, nativeQuery = true)
    Optional<AccountVerification> findOTPByByUserAndNotExpired(Long userId, LocalDateTime now);

    @Query(value = """
        SELECT * FROM account_verifications WHERE user_id=?1 AND expired_at >= cast(?2 as timestamp)
            AND token IS NOT NULL AND verification_type=?3 ORDER BY id DESC LIMIT 1;
        """, nativeQuery = true)
    Optional<AccountVerification> findTokenByUserAndNotExpired(Long userId, LocalDateTime now, String verificationType);

    @Query(value = """
        SELECT * FROM account_verifications WHERE user_id=?1 AND verification_type=?2
             AND expired_at >= cast(?3 as timestamp) AND otp IS NOT NULL ORDER BY id DESC LIMIT 1;
        """, nativeQuery = true)
    Optional<AccountVerification> findOTPByByUserAndVerificationTypeAndNotExpired(Long userId, String verificationType, LocalDateTime now);

}
