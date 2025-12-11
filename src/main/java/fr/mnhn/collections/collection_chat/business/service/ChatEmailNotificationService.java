package fr.mnhn.collections.collection_chat.business.service;

import fr.mnhn.collections.collection_chat.business.mapper.ChatMessageMapper;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.remote.ChatEmailNotification;
import fr.mnhn.collections.collection_chat.remote.CollectionApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class ChatEmailNotificationService {
    private final CollectionApiService collectionApiService;
    private final ChatMessageMapper chatMessageMapper;
    private final ConcurrentHashMap<ChatEmailNotification, LocalDateTime> chatEmailNotificationLocalDateTimeConcurrentHashMap = new ConcurrentHashMap<>();

    private final int intervalBetweenMessages;

    ChatEmailNotificationService(CollectionApiService collectionApiService,
                                 ChatMessageMapper chatMessageMapper,
                                 @Value("${task.send-email-notification.interval}") int intervalBetweenMessages) {
        this.collectionApiService = collectionApiService;
        this.chatMessageMapper = chatMessageMapper;
        this.intervalBetweenMessages = intervalBetweenMessages;
    }

    /**
     * transform a chatMessage to a chatEmailnotification and add or update the lastDateTime in the map
     *
     * @param chatMessage
     */
    public void addChatMessageToNotificationMap(ChatMessage chatMessage, boolean internal) {

        if (chatMessage == null) {
            return;
        }
        if (internal && chatMessage.getTaggedUsers() != null) {
            for (UUID taggedUserId : chatMessage.getTaggedUsers()) {
                var notification = chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, taggedUserId);
                chatEmailNotificationLocalDateTimeConcurrentHashMap.put(notification, LocalDateTime.now());
            }
        } else {
            var notification = chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, null);
            chatEmailNotificationLocalDateTimeConcurrentHashMap.put(notification, LocalDateTime.now());
        }
    }

    /**
     * used by the scheduler - send a notification if the last chatMessage was 3 minutes ago
     */
    public void sendEmailNotification() {
        var nowMinus3Minutes = LocalDateTime.now().minusMinutes(intervalBetweenMessages);

        chatEmailNotificationLocalDateTimeConcurrentHashMap.entrySet().forEach(entry -> {
            if (entry.getValue().isBefore(nowMinus3Minutes)) {
                log.info("Send chat notification to: {}", entry.getKey().taggedUser());
                collectionApiService.sendChatEmailNotification(entry.getKey());
                chatEmailNotificationLocalDateTimeConcurrentHashMap.remove(entry.getKey());
            }
        });
    }
}
