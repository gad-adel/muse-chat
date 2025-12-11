package fr.mnhn.collections.collection_chat.web.model;

import java.util.Set;
import java.util.UUID;

public record InputChatMessage(String content, Set<UUID> taggedUsers) {
}
