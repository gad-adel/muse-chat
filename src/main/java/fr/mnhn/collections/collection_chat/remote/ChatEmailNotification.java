package fr.mnhn.collections.collection_chat.remote;

import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;

import java.util.UUID;

public record ChatEmailNotification(ChatMessageTopic chatTopic,
                                    UUID topicObjectId,
                                    String senderEmail,
                                    boolean internal,
                                    boolean sendByApplicant,
                                    UUID taggedUser) {
}
