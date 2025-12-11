package fr.mnhn.collections.collection_chat.web.model;

import java.util.UUID;

public record NotificationNewMessageProjectLevel(UUID topicId, boolean internalNewMessage, boolean externalNewMessage) {
}
