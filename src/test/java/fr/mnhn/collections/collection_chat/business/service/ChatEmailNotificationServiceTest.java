package fr.mnhn.collections.collection_chat.business.service;

import fr.mnhn.collections.collection_chat.business.mapper.ChatMessageMapper;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.remote.ChatEmailNotification;
import fr.mnhn.collections.collection_chat.remote.CollectionApiService;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatEmailNotificationServiceTest {
    @Mock
    private CollectionApiService collectionApiService;
    @Mock
    private ChatMessageMapper chatMessageMapper;

    private ChatEmailNotificationService chatEmailNotificationService;

    @BeforeEach
    void setUp() {
        int intervalBetweenMessages = 3;
        chatEmailNotificationService = new ChatEmailNotificationService(collectionApiService, chatMessageMapper, intervalBetweenMessages);
    }

    @Nested
    @DisplayName("addChatMessageToNotificationMap")
    class addChatMessageToNotificationMap {
        @Test
        void should_addChatMessageToNotificationMap_addMessageToMap_NoTaggedUser() {
            UUID uuid = UUID.randomUUID();
            ChatMessage chatMessage = ChatMessage.builder().senderEmail("email").topic(ChatMessageTopic.projects).topicObjectId(uuid).sentByApplicant(true).internalChat(false).build();

            when(chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, null)).thenReturn(new ChatEmailNotification(ChatMessageTopic.projects, uuid, "email", true, false, null));

            chatEmailNotificationService.addChatMessageToNotificationMap(chatMessage, true);
            verify(chatMessageMapper).chatMessageToChatEmailNotification(chatMessage, null);
        }

        @Test
        void should_addChatMessageToNotificationMap_addMessageToMap_WithTaggedUser() {
            UUID uuid = UUID.randomUUID();
            UUID taggedUser1 = UUID.randomUUID();
            UUID taggedUser2 = UUID.randomUUID();
            ChatMessage chatMessage = ChatMessage.builder()
                    .senderEmail("email")
                    .topic(ChatMessageTopic.projects)
                    .topicObjectId(uuid)
                    .sentByApplicant(true)
                    .internalChat(false)
                    .taggedUsers(Set.of(taggedUser1, taggedUser2)).build();

            when(chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, taggedUser1)).thenReturn(new ChatEmailNotification(ChatMessageTopic.projects, uuid, "email", true, false, taggedUser1));
            when(chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, taggedUser2)).thenReturn(new ChatEmailNotification(ChatMessageTopic.projects, uuid, "email", true, false, taggedUser2));

            chatEmailNotificationService.addChatMessageToNotificationMap(chatMessage, true);
            verify(chatMessageMapper).chatMessageToChatEmailNotification(chatMessage, taggedUser1);
            verify(chatMessageMapper).chatMessageToChatEmailNotification(chatMessage, taggedUser2);
        }
    }

    @Nested
    @DisplayName("sendEmailNotification")
    class sendEmailNotification {


        @Test
        void should_sendEmailNotification_doNothingIfnoNotificationIsOldEnough() {
            UUID uuid = UUID.randomUUID();
            UUID taggedUserId = UUID.randomUUID();
            ChatMessage chatMessage = ChatMessage.builder().senderEmail("email").topic(ChatMessageTopic.projects).topicObjectId(uuid).sentByApplicant(true).internalChat(false).taggedUsers(Set.of(taggedUserId)).build();

            when(chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, taggedUserId)).thenReturn(new ChatEmailNotification(ChatMessageTopic.projects, uuid, "email", true, false, taggedUserId));

            chatEmailNotificationService.addChatMessageToNotificationMap(chatMessage, true);
            chatEmailNotificationService.sendEmailNotification();

            verify(collectionApiService, never()).sendChatEmailNotification(any());
        }

        @Test
        void should_sendEmailNotification_callApi() {
            UUID uuid = UUID.randomUUID();
            ChatEmailNotification chatEmailNotification = new ChatEmailNotification(ChatMessageTopic.projects, uuid, "email", false, true, null);

            ConcurrentHashMap<ChatEmailNotification, LocalDateTime> fakeMap = new ConcurrentHashMap<>();
            fakeMap.put(chatEmailNotification, LocalDateTime.now().minusMinutes(5));

            ReflectionTestUtils.setField(chatEmailNotificationService, "chatEmailNotificationLocalDateTimeConcurrentHashMap", fakeMap);

            chatEmailNotificationService.sendEmailNotification();

            verify(collectionApiService).sendChatEmailNotification(any());
        }
    }
}
