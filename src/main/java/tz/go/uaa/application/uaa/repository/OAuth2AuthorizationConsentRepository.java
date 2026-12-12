package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.OAuth2AuthorizationConsent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OAuth2AuthorizationConsentRepository extends JpaRepository<OAuth2AuthorizationConsent, OAuth2AuthorizationConsent.ConsentId> {

    // All scopes a user has approved across all clients
    List<OAuth2AuthorizationConsent> findByPrincipalName(String principalName);

    // All users who have consented to a specific client
    List<OAuth2AuthorizationConsent> findByRegisteredClientId(String registeredClientId);
}