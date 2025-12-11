package fr.mnhn.collections.collection_chat.technical.security;

import io.micrometer.core.instrument.simple.SimpleConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

@Slf4j
@Configuration
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

	@Bean
	public AuthorizationManager<Message<?>> messageAuthorizationManager(MessageMatcherDelegatingAuthorizationManager.Builder messages) {
		messages.nullDestMatcher().authenticated()
				.simpDestMatchers("/ws-collections-internal").hasAnyRole(Role.managerRoles) // Private chat (internal)
				.simpSubscribeDestMatchers("/ws-collections-internal/history-internal/**").hasAnyRole(Role.managerRoles) // Can subscribe history
				.simpMessageDestMatchers("/ws-collections-internal/**").hasAnyRole(Role.managerRoles) // Can send message to /ws-collections-internal/**
				.simpSubscribeDestMatchers("/topic-internal/**").hasAnyRole(Role.managerRoles)  // Can subscribe to /topic-internal/**
				.simpMessageDestMatchers("/topic-internal/**").denyAll() // Can't send message to topic-internal
				.simpDestMatchers("/ws-collections").authenticated() // Public chat (external)
				.simpSubscribeDestMatchers("/ws-collections/history/**").authenticated() // Can subscribe history
				.simpMessageDestMatchers("/ws-collections/applicant/**").hasRole(Role.APPLICANT.name()) // Can send message to /ws-collections/**
				.simpMessageDestMatchers("/ws-collections/read/**").authenticated()
				.simpMessageDestMatchers("/ws-collections/manager/**").hasAnyRole(Role.managerRoles) // Can subscribe to /topic/**
				.simpSubscribeDestMatchers("/topic/**").authenticated() // Can subscribe to /topic/**
				.simpMessageDestMatchers("/topic/**").denyAll() // Can't send message to topic
				.anyMessage().denyAll(); // All others denied
		return messages.build();
	}
}
