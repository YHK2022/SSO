package tz.go.uaa.application.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "oauth2_authorization_consent")
@IdClass(OAuth2AuthorizationConsent.ConsentId.class)
public class OAuth2AuthorizationConsent {

    @Id
    @Column(name = "registered_client_id", length = 100, nullable = false)
    private String registeredClientId;

    @Id
    @Column(name = "principal_name", length = 200, nullable = false)
    private String principalName;

    /**
     * Space-separated list of scopes the user has approved for this client.
     * Stored as "SCOPE_read SCOPE_profile SCOPE_email" — Spring prefixes
     * scope names with "SCOPE_" when storing as authorities.
     */
    @Column(name = "authorities", length = 1000, nullable = false)
    private String authorities;

    // ── Composite PK class ───────────────────────────────────────────────────

    public static class ConsentId implements Serializable {
        private String registeredClientId;
        private String principalName;

        public ConsentId() {
        }

        public ConsentId(String registeredClientId, String principalName) {
            this.registeredClientId = registeredClientId;
            this.principalName = principalName;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ConsentId that)) return false;
            return Objects.equals(registeredClientId, that.registeredClientId)
                    && Objects.equals(principalName, that.principalName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(registeredClientId, principalName);
        }
    }

    public OAuth2AuthorizationConsent(String registeredClientId, String principalName, String authorities) {
        this.registeredClientId = registeredClientId;
        this.principalName = principalName;
        this.authorities = authorities;
    }
}