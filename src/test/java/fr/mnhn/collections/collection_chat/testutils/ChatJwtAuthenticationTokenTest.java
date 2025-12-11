package fr.mnhn.collections.collection_chat.testutils;

import fr.mnhn.collections.collection_chat.technical.security.keycloak.ChatJwtAuthenticationToken;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
public class ChatJwtAuthenticationTokenTest extends ChatJwtAuthenticationToken {
    private String email;
    private String username;

    public ChatJwtAuthenticationTokenTest() {
        super(new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(30),
                Map.of("alg", "none"),
                Map.of("sub", "UUID")
        ), null, null);
    }

}
