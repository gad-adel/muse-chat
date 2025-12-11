package fr.mnhn.collections.collection_chat.web.model;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record OutputChatMessage(String content, String sender,String senderEmail, LocalDateTime timestamp, boolean sentByApplicant,
                                Set<UUID> taggedUsers) {
}
