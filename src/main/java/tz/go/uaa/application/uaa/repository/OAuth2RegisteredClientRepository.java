package tz.go.uaa.application.uaa.repository;

import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OAuth2RegisteredClientRepository extends JpaRepository<OAuth2RegisteredClient, String> {

    Optional<OAuth2RegisteredClient> findByClientId(String clientId);

    @Query("SELECT authorities FROM OAuth2RegisteredClient WHERE clientId = ?1")
    String getOauth2ClientAuthorities(String clientId);

    Optional<OAuth2RegisteredClient> findFirstById(String id);
}