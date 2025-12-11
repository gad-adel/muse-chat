package fr.mnhn.collections.collection_chat.technical.security;

import fr.mnhn.collections.collection_chat.technical.security.keycloak.KeycloakService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Slf4j
@Service
public class WebSocketAuthenticationService {

	private final KeycloakService keycloakService;

	public WebSocketAuthenticationService(@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String serverAuthBaseURL) {
		final RestClient restClient = RestClient.builder()
				.baseUrl(serverAuthBaseURL)
				.build();
		final RestClientAdapter adapter = RestClientAdapter.create(restClient);
		final HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
		keycloakService = factory.createClient(KeycloakService.class);
	}

	public boolean validateToken(String accessToken) {
		if (StringUtils.hasText(accessToken)) {
			final ResponseEntity<Void> res = keycloakService.getUserInfo(accessToken);
			return res.getStatusCode().is2xxSuccessful();
		}
		return false;
	}
}
