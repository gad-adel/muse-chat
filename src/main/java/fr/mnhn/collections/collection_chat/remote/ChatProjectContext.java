package fr.mnhn.collections.collection_chat.remote;

import org.springframework.lang.NonNull;

import java.util.UUID;

public record ChatProjectContext(@NonNull UUID projectId, @NonNull String userEmail) {
}