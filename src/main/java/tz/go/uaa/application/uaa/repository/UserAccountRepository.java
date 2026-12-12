package tz.go.uaa.application.uaa.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import tz.go.uaa.application.entity.UserAccount;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long>, JpaSpecificationExecutor<UserAccount> {

    @Query("from UserAccount ua where ua.username=?1 AND ua.enabled=true")
    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findFirstByEmailIgnoreCase(String email);

	Optional<UserAccount> findFirstByUid(UUID uid);

	Optional<UserAccount> findFirstByUsername(String username);

    Optional<UserAccount> findFirstByPhoneNumber(String phoneNumber);

    @Transactional
    @Modifying
    @Query(value = """
            update user_accounts set account_non_locked = true, lockout_time = null,
                   lock_time = null, login_attempt_count =:count where id =:userId
        """, nativeQuery = true)
    void resetLoginAttemptCount(Long userId, short count);

    @Transactional
    @Modifying
    @Query(value = "update user_accounts set login_attempt_count =:count where id =:userId", nativeQuery = true)
    void incrementAttemptCount(Long userId, short count);

    @Transactional
    @Modifying
    @Query(value = """
            update user_accounts set account_non_locked = false, lock_time = now(), lockout_time = CAST(:lockOutTime as TIMESTAMP),
                   login_attempt_count =:maxAttempts where id =:userId
        """, nativeQuery = true)
    void lockUserAccount(Long userId, Integer maxAttempts, LocalDateTime lockOutTime);

    Optional<UserAccount> findFirstById(Long id);

}