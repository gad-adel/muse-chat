package fr.mnhn.collections.collection_chat.technical.security.keycloak;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Transient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Collection;

@Transient
public class ChatJwtAuthenticationToken extends JwtAuthenticationToken {

	public ChatJwtAuthenticationToken(Jwt jwt, Collection<? extends GrantedAuthority> authorities, String name) {
		super(jwt, authorities, name);
	}

	public String getEmail() {
		return this.getClaim("email");
	}

	public String getUsername() {
		return this.getClaim("name");
	}

	private String getClaim(String claimName) {
		return getToken().getClaimAsString(claimName);
	}
}
