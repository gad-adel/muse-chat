package fr.mnhn.collections.collection_chat.persistence.entity;

import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
@RedisHash("CollectionsChatMessage")
public class ChatMessage {
    @Id
    private String id;

    private String senderEmail;

    private String senderUsername;

    private boolean sentByApplicant;

    @Indexed
    private boolean internalChat;

    @Indexed
    private ChatMessageTopic topic;

    @Indexed
    private UUID topicObjectId;

    private String content;

    private LocalDateTime timestamp;

    private Set<UUID> taggedUsers;

}
