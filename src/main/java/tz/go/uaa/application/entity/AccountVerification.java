package tz.go.uaa.application.entity;

import tz.go.uaa.application.enums.AccountVerificationType;
import io.leangen.graphql.annotations.GraphQLIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "account_verifications")
@SQLDelete(sql = "UPDATE account_verifications SET deleted = TRUE, active = FALSE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted = FALSE")
public class AccountVerification extends MinBaseEntity {

    @GraphQLIgnore
    private String token;

    private String email;

    private Boolean tokenUsed = false;

    @GraphQLIgnore
    @Column(name = "otp", nullable = true)
    private String otp;

    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP default CURRENT_TIMESTAMP")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "expired_at", updatable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime expiredAt;

    @OneToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserAccount user;

    private String redirectionUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true, columnDefinition = "VARCHAR(50)")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private AccountVerificationType verificationType;

    public AccountVerification() {
    }

    public AccountVerification(boolean generate, UserAccount user, AccountVerificationType verificationType, int minutesToExpire) {
        if (generate) {
            this.expiredAt = LocalDateTime.now().plusMinutes(minutesToExpire);
            this.token = UUID.randomUUID().toString();
            this.user = user;
            this.email = user.getEmail();
            this.verificationType = verificationType;
        }
    }

    public AccountVerification(UserAccount user, String otp, AccountVerificationType verificationType, int minutesToExpire) {
        this.expiredAt = LocalDateTime.now().plusMinutes(minutesToExpire);
        this.otp = otp;
        this.user = user;
        this.email = user.getEmail();
        this.verificationType = verificationType;
    }
}