package tz.go.uaa.application.config.loggedUser;


import tz.go.uaa.application.entity.Institution;
import tz.go.uaa.application.entity.UserAccount;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoggedUserDetails {
    private Long id;
    private UUID uid;
    private String email;
    private boolean internalUser;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;
    private boolean enabled;
    private String firstName;
    private String middleName;
    private String lastName;
    private String phoneNumber;
    private boolean phoneVerified;
    private Long institutionId;
    private List<String> authorities = new ArrayList<>();
    private UserAccount userAccount;

    public LoggedUserDetails(UserAccount userAccount) {
        this.id = userAccount.getId();
        this.uid = userAccount.getUid();
        this.email = userAccount.getEmail();
        this.internalUser = userAccount.isInternalUser();
        this.accountNonExpired = userAccount.isAccountNonExpired();
        this.accountNonLocked = userAccount.isAccountNonLocked();
        this.credentialsNonExpired = userAccount.isCredentialsNonExpired();
        this.enabled = userAccount.isEnabled();
        this.firstName = userAccount.getFirstName();
        this.middleName = userAccount.getMiddleName();
        this.lastName = userAccount.getLastName();
        this.phoneNumber = userAccount.getPhoneNumber();
        this.phoneVerified = userAccount.isPhoneVerified();
        this.institutionId = Optional.ofNullable(userAccount.getInstitution()).map(Institution::getId).orElse(null);
        this.userAccount = userAccount;
    }
}