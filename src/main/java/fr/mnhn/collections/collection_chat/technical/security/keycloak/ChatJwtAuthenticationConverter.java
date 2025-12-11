package fr.mnhn.collections.collection_chat.technical.security.keycloak;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;

import java.util.Collection;

public class ChatJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
	private final Converter<Jwt, Collection<GrantedAuthority>> jwtGrantedAuthoritiesConverter = new KeycloakJwtRolesConverter();

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		final Collection<GrantedAuthority> authorities = this.jwtGrantedAuthoritiesConverter.convert(jwt);

		final String principalClaimValue = jwt.getClaimAsString(JwtClaimNames.SUB);
		return new ChatJwtAuthenticationToken(jwt, authorities, principalClaimValue);
	}
}
