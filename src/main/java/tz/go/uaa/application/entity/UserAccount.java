package tz.go.uaa.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.leangen.graphql.annotations.GraphQLIgnore;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "user_accounts")
@SQLDelete(sql = "UPDATE user_accounts SET deleted = TRUE, active = FALSE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted = FALSE")
public class UserAccount extends BaseEntity implements UserDetails {

    @Column(name = "first_name", nullable = false)
    private String firstName;

    private String middleName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "phone_verified", columnDefinition = "boolean default false")
    private boolean phoneVerified = false;

    @Column(name = "internal_user", columnDefinition = "boolean default false")
    private boolean internalUser = false;

    @JsonIgnore
    @GraphQLIgnore
    private String password;

    @JoinTable(name = "role_users", joinColumns = {
            @JoinColumn(name = "user_id", referencedColumnName = "id")}, inverseJoinColumns = {
            @JoinColumn(name = "role_id", referencedColumnName = "id")})
    @ManyToMany(fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Role> roles = new ArrayList<>();

    @ManyToOne(optional = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "institution_id", referencedColumnName = "id")
    private Institution institution;

    @JsonIgnore
    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @CreationTimestamp
    @JsonIgnore
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @JsonIgnore
    private LocalDateTime updatedAt;

    @Column(name = "login_attempt_count", columnDefinition = "integer default 0")
    private Integer loginAttemptCount;

    @Column(name = "lockout_time")
    private LocalDateTime lockoutTime;

    @Column(columnDefinition = "boolean default true")
    private boolean accountNonLocked = true;

    @Column(columnDefinition = "boolean default true")
    private boolean accountNonExpired = true;

    @Column(columnDefinition = "boolean default true")
    private boolean credentialsNonExpired = true;

    @Column(columnDefinition = "boolean default true")
    private boolean enabled = true;

    @Column(columnDefinition = "boolean default false")
    private Boolean firstLogin = false;

    @Transient
    @JsonIgnore
    private Collection<? extends GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Transient
    private String fullName;

    public String getFullName() {
        return this.middleName != null
                ? this.firstName + " " + this.middleName + " " + this.lastName
                : this.firstName + " " + this.lastName;
    }

}
