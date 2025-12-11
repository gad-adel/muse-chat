package fr.mnhn.collections.collection_chat.web.model;

import java.util.Set;

public record NotificationsNewMessage(NotificationNewMessageProjectLevel projectNewMessage,
                                      Set<NotificationNewMessageProjectLevel> requirementsNewMessage,
                                      Set<NotificationNewMessageProjectLevel> subrequirementsNewMessage) {
}
