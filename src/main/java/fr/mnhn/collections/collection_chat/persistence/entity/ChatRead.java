package fr.mnhn.collections.collection_chat.persistence.entity;

import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
@RedisHash("CollectionsChatRead")
public class ChatRead {
    @Id
    private String id;

    @Indexed
    private String readerEmail;

    @Indexed
    private boolean internalChat;

    @Indexed
    private ChatMessageTopic topic;

    @Indexed
    private UUID topicObjectId;

    private LocalDateTime timestamp;
}
