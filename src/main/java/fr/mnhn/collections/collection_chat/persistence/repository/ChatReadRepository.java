package fr.mnhn.collections.collection_chat.persistence.repository;

import fr.mnhn.collections.collection_chat.persistence.entity.ChatRead;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatReadRepository extends CrudRepository<ChatRead, String> {
    Optional<ChatRead> getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(boolean internalChat, ChatMessageTopic topic, UUID topicObjectId, String readerEmail);
}
