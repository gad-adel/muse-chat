package fr.mnhn.collections.collection_chat.technical.security.keycloak;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Keycloak JWT roles converter. This converter extract Keycloak realm roles from JWT access token and map them with a
 * specific prefix for spring security role handling.
 */
public class KeycloakJwtRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
	private static final String PREFIX_RESOURCE_ROLE = "ROLE_";

	/**
	 * Name of the claim containing the realm level roles
	 */
	private static final String CLAIM_REALM_ACCESS = "realm_access";
	/**
	 * Name of the realm access claim containing roles.
	 */
	private static final String CLAIM_ROLES = "roles";

	/**
	 * Extracts the realm and resource level roles from a JWT token distinguishing between them using prefixes.
	 */
	@Override
	public Collection<GrantedAuthority> convert(Jwt jwt) {
		// Collection that will hold the extracted roles
		final Collection<GrantedAuthority> grantedAuthorities = new ArrayList<>();

		// Realm roles : get the part of the access token that holds the roles assigned on realm level
		final Map<String, Collection<String>> realmAccess = jwt.getClaim(CLAIM_REALM_ACCESS);

		// Verify that the claim exists and is not empty
		if (CollectionUtils.isEmpty(realmAccess)) {
			return null;
		}

		// From the realm_access claim get the roles
		final Collection<String> roles = realmAccess.get(CLAIM_ROLES);
		// Check if any roles are present
		if (roles != null && !roles.isEmpty()) {
			// Iterate of the roles and add them to the granted authorities
			final List<SimpleGrantedAuthority> realmRoles = roles.stream()
					// Prefix all realm roles with PREFIX_RESOURCE_ROLE value
					.map(role -> new SimpleGrantedAuthority(PREFIX_RESOURCE_ROLE + role))
					.toList();
			grantedAuthorities.addAll(realmRoles);
		}
		return grantedAuthorities;
	}
}
