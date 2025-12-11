package fr.mnhn.collections.collection_chat.technical.security.keycloak;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;

/**
 * HTTP interface for Keycloak
 */
public interface KeycloakService {
    @GetExchange("/protocol/openid-connect/userinfo")
    ResponseEntity<Void> getUserInfo(@RequestHeader("Authorization") String accessToken);
}
