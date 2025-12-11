package fr.mnhn.collections.collection_chat.technical.config;

import fr.mnhn.collections.collection_chat.technical.security.CollectionAuthorizationChannelInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Slf4j
@RequiredArgsConstructor
@Configuration
@EnableWebSocketMessageBroker
@Order(Ordered.HIGHEST_PRECEDENCE + 99)
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	public static final String WEBSOCKET_PATH_INTERNAL = "/collections-room-internal";
	public static final String WEBSOCKET_APP_INTERNAL = "/ws-collections-internal";
	public static final String WEBSOCKET_TOPIC_INTERNAL = "/topic-internal";

	public static final String WEBSOCKET_PATH_EXTERNAL = "/collections-room";
	public static final String WEBSOCKET_APP_EXTERNAL = "/ws-collections";
	public static final String WEBSOCKET_TOPIC_EXTERNAL = "/topic";

	private final CollectionAuthorizationChannelInterceptor authorizationChannelInterceptor;

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry
				.setErrorHandler(new ChatStompErrorHandler())
				.addEndpoint(WEBSOCKET_PATH_INTERNAL , WEBSOCKET_PATH_EXTERNAL)
				.withSockJS()
				.setSessionCookieNeeded(false);
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry) {
		registry.setApplicationDestinationPrefixes(WEBSOCKET_APP_INTERNAL, WEBSOCKET_APP_EXTERNAL);
		registry.enableSimpleBroker(WEBSOCKET_TOPIC_INTERNAL, WEBSOCKET_TOPIC_EXTERNAL);
		registry.setUserDestinationPrefix("/user");
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(authorizationChannelInterceptor);
	}
}
