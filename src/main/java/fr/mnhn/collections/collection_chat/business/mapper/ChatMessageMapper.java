package fr.mnhn.collections.collection_chat.business.mapper;

import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.remote.ChatEmailNotification;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.InputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.OutputChatMessage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ChatMessageMapper {

    /**
     * Map domain message to output chat message.
     *
     * @param chatMessage        {@link ChatMessage}
     * @param internalChatTarget target chat is internal or not
     * @return {@link OutputChatMessage}
     */
    public OutputChatMessage domainToOutput(final ChatMessage chatMessage,
                                            final boolean internalChatTarget) {
        if (chatMessage == null) {
            return null;
        }

        // Check if message sent to external chat to mask managers identity
        final String displayUsername = internalChatTarget || chatMessage.isSentByApplicant() ? chatMessage.getSenderUsername() : null;

        return new OutputChatMessage(
                chatMessage.getContent(),
                displayUsername,
                chatMessage.getSenderEmail(),
                chatMessage.getTimestamp(),
                chatMessage.isSentByApplicant(),
                chatMessage.getTaggedUsers()
        );
    }

    /**
     * Map input chat message to domain.
     *
     * @param inputChatMessage {@link InputChatMessage}
     * @param userEmail        connected user email
     * @param username         connected user name
     * @param topicObjectId    topic object (project or subrequirement) id {@link UUID}
     * @param chatMessageTopic {@link ChatMessageTopic}
     * @param isApplicant      sender is applicant
     * @param internalChat     chat is internal
     * @return {@link ChatMessage}
     */
    public ChatMessage inputToNewDomain(final InputChatMessage inputChatMessage,
                                        final String userEmail,
                                        final String username,
                                        final UUID topicObjectId,
                                        final ChatMessageTopic chatMessageTopic,
                                        final boolean isApplicant,
                                        final boolean internalChat) {
        if (inputChatMessage == null) {
            return null;
        }
        return new ChatMessage(
                null,
                userEmail,
                username,
                isApplicant,
                internalChat,
                chatMessageTopic,
                topicObjectId,
                inputChatMessage.content(),
                LocalDateTime.now(),
                inputChatMessage.taggedUsers()
        );
    }

    /**
     * map a chatMessage to a ChatEmailNotification
     *
     * @param chatMessage {@link ChatMessage}
     * @return {@link ChatEmailNotification}
     */
    public ChatEmailNotification chatMessageToChatEmailNotification(ChatMessage chatMessage, UUID taggedUserId) {
        if (chatMessage == null) {
            return null;
        }
        return new ChatEmailNotification(chatMessage.getTopic(),
                chatMessage.getTopicObjectId(),
                chatMessage.getSenderEmail(),
                chatMessage.isInternalChat(),
                chatMessage.isSentByApplicant(),
                taggedUserId);
    }
}
