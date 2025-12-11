package fr.mnhn.collections.collection_chat.web.model;

import java.util.Arrays;
import java.util.Optional;

public enum ChatMessageTopic {
    projects,
    requirements,
    subrequirements;

    public static Optional<ChatMessageTopic> getFromString(String raw) {
        return Arrays.stream(values())
                .filter(chatMessageTopic -> chatMessageTopic.name().equalsIgnoreCase(raw))
                .findFirst();
    }
}
