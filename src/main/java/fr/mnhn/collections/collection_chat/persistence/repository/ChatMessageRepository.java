package fr.mnhn.collections.collection_chat.persistence.repository;

import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends CrudRepository<ChatMessage, String> {
    List<ChatMessage> findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampAsc(boolean internalChat, ChatMessageTopic topic, UUID topicObjectId);

    List<ChatMessage> findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(boolean internalChat, ChatMessageTopic topic, UUID topicObjectId);
}