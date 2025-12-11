package fr.mnhn.collections.collection_chat.remote;


import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;

import java.util.UUID;

public record ChatAccessCheck(ChatMessageTopic chatTopic,
							  String userEmail,
							  UUID topicObjectId,
							  boolean internal) {

}
