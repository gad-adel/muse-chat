package fr.mnhn.collections.collection_chat.technical.security;

import fr.mnhn.collections.collection_chat.remote.CollectionApiService;
import fr.mnhn.collections.collection_chat.technical.security.keycloak.ChatJwtAuthenticationConverter;
import fr.mnhn.collections.collection_chat.technical.security.keycloak.ChatJwtAuthenticationToken;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class CollectionAuthorizationChannelInterceptor implements ChannelInterceptor {

    private final WebSocketAuthenticationService webSocketAuthenticationService;
    private final JwtDecoder jwtDecoder;
    private final CollectionApiService collectionApiService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        final StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        // Validate connection (access token)
        if (accessor != null) {
            if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                final String authorization = accessor.getFirstNativeHeader("Authorization");
                final boolean validatedToken = webSocketAuthenticationService.validateToken(authorization);
                if (StringUtils.hasText(authorization) && validatedToken) {
                    final String accessToken = authorization.split(" ")[1];
                    final Jwt jwt = jwtDecoder.decode(accessToken);
                    final ChatJwtAuthenticationConverter converter = new ChatJwtAuthenticationConverter();
                    final AbstractAuthenticationToken authentication = converter.convert(jwt);
                    accessor.setUser(authentication);
                }
            }
            if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                this.checkSubscribeDestination(accessor);
            }
        }

        return message;
    }

    private void checkSubscribeDestination(StompHeaderAccessor accessor) {
        final ChatJwtAuthenticationToken authenticationToken = (ChatJwtAuthenticationToken) accessor.getUser();
        if (authenticationToken == null) {
            throw new AccessDeniedException("No token found");
        }

        final String connectedUserEmail = authenticationToken.getEmail();
        final String destination = accessor.getDestination();

        if (!StringUtils.hasText(destination)) {
            throw new AccessDeniedException("User is not authorized to access this resource"); // should not happen
        }

        final String clearedDestination = this.clearDestination(destination);
        final String[] split = clearedDestination.split("/");

        final boolean internalChat = this.isInternalChat(split);
        final ChatMessageTopic chatMessageTopic = this.getChatMessageTopic(split);
        final UUID topicObjectId = this.getTopicObjectId(split);

        final boolean accessGranted = collectionApiService.checkCollectionAccess(
                chatMessageTopic,
                topicObjectId,
                connectedUserEmail,
                internalChat
        );

        if (!accessGranted) {
            throw new AccessDeniedException("User is not authorized to access this resource");
        }
    }

    private String clearDestination(final String destination) {
        if (destination.startsWith("/")) {
            return destination.substring(1);
        }
        return destination;
    }

    private UUID getTopicObjectId(final String[] split) {
        final int topicObjectIdIndex;
        if (this.isTopic(split)) {
            topicObjectIdIndex = 2;
        } else {
            topicObjectIdIndex = 3;
        }
        return UUID.fromString(split[topicObjectIdIndex]);
    }

    private ChatMessageTopic getChatMessageTopic(final String[] split) {
        final int chatMessageTopicIndex;
        if (this.isTopic(split)) {
            chatMessageTopicIndex = 1;
        } else {
            chatMessageTopicIndex = 2;
        }
        return ChatMessageTopic.getFromString(split[chatMessageTopicIndex]).orElseThrow(() -> new IllegalArgumentException("Invalid topic name"));
    }

    private boolean isInternalChat(final String[] destinationSplit) {
        final String topicOrAppDestPart = destinationSplit[0];
        if ("ws-collections".equals(topicOrAppDestPart) || "topic".equals(topicOrAppDestPart)) {
            return false;
        } else if ("ws-collections-internal".equals(topicOrAppDestPart) || "topic-internal".equals(topicOrAppDestPart)) {
            return true;
        } else {
            throw new AccessDeniedException("User is not authorized to access this resource");
        }
    }

    private boolean isTopic(final String[] destinationSplit) {
        return destinationSplit[0].startsWith("topic");
    }
}
