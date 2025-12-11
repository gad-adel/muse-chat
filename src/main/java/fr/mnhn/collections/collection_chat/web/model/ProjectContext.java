package fr.mnhn.collections.collection_chat.web.model;

import java.util.Set;
import java.util.UUID;

public record ProjectContext(UUID projectId, Set<UUID> requirementsId, Set<UUID> subrequirementsIds) {
}
