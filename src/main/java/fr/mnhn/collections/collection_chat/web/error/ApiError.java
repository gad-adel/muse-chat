package fr.mnhn.collections.collection_chat.web.error;

import java.util.UUID;


/**
 * A record that represents an error sent to API client.
 *
 * @param errorUUID error uniq identifier {@link UUID}
 * @param errorCode error code {@link ErrorCode}
 */
public record ApiError(UUID errorUUID, ErrorCode errorCode) {
}
