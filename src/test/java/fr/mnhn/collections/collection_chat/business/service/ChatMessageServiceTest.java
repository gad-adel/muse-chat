package fr.mnhn.collections.collection_chat.business.service;

import fr.mnhn.collections.collection_chat.business.mapper.ChatMessageMapper;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatRead;
import fr.mnhn.collections.collection_chat.persistence.repository.ChatMessageRepository;
import fr.mnhn.collections.collection_chat.persistence.repository.ChatReadRepository;
import fr.mnhn.collections.collection_chat.remote.CollectionApiService;
import fr.mnhn.collections.collection_chat.testutils.ChatJwtAuthenticationTokenTest;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.InputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.NotificationNewMessageProjectLevel;
import fr.mnhn.collections.collection_chat.web.model.NotificationsNewMessage;
import fr.mnhn.collections.collection_chat.web.model.OutputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.ProjectContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatMessageServiceTest {
    @Mock
    private ChatMessageRepository chatMessageRepository;
    @Mock
    private ChatReadRepository chatReadRepository;
    @Mock
    private ChatMessageMapper chatMessageMapper;
    @Mock
    private ChatEmailNotificationService chatEmailNotificationService;
    @Mock
    private CollectionApiService collectionApiService;
    @InjectMocks
    private ChatMessageService chatMessageService;

    @Test
    void should_getChatMessagesHistory_ok() {
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");

        UUID topicObjectId = UUID.randomUUID();
        UUID messageId = UUID.randomUUID();
        ChatMessage message = ChatMessage.builder().id(messageId.toString()).build();
        List<ChatMessage> chatMessages = List.of(message);
        OutputChatMessage outputChatMessage = new OutputChatMessage("content", "sender", "sender@mail.fr", LocalDateTime.now(), true, null);

        when(chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampAsc(false, ChatMessageTopic.projects, topicObjectId)).thenReturn(chatMessages);
        when(chatMessageMapper.domainToOutput(message, false)).thenReturn(outputChatMessage);

        var history = chatMessageService.getChatMessagesHistory(ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken, false);

        assertThat(history).hasSize(1).first().isEqualTo(outputChatMessage);
        verify(chatMessageRepository).findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampAsc(false, ChatMessageTopic.projects, topicObjectId);
    }

    @Test
    void should_processExternalChatMessage_applicant() {
        UUID topicObjectId = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");
        InputChatMessage inputChatMessage = new InputChatMessage("content", Set.of());
        ChatMessage chatMessage = ChatMessage.builder().id(UUID.randomUUID().toString()).build();

        when(chatMessageMapper.inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, true, false))
                .thenReturn(chatMessage);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);

        chatMessageService.processExternalChatMessage(inputChatMessage, ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken, true);

        verify(chatMessageMapper).inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, true, false);
        verify(chatMessageMapper).domainToOutput(chatMessage, false);
        verify(chatEmailNotificationService).addChatMessageToNotificationMap(chatMessage, false);
        verify(chatReadRepository).getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(false, ChatMessageTopic.projects, topicObjectId, "email");
    }

    @Test
    void should_processExternalChatMessage_manager() {
        UUID topicObjectId = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");
        InputChatMessage inputChatMessage = new InputChatMessage("content", Set.of());
        ChatMessage chatMessage = ChatMessage.builder().id(UUID.randomUUID().toString()).build();

        when(chatMessageMapper.inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, false))
                .thenReturn(chatMessage);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);

        chatMessageService.processExternalChatMessage(inputChatMessage, ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken, false);

        verify(chatMessageMapper).inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, false);
        verify(chatMessageMapper).domainToOutput(chatMessage, false);
        verify(chatEmailNotificationService).addChatMessageToNotificationMap(chatMessage, false);
        verify(chatReadRepository).getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(false, ChatMessageTopic.projects, topicObjectId, "email");
    }

    @Test
    void should_processInternalChatMessage_withoutTaggedUser() {
        UUID topicObjectId = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");
        InputChatMessage inputChatMessage = new InputChatMessage("content", Set.of());
        ChatMessage chatMessage = ChatMessage.builder().id(UUID.randomUUID().toString()).build();

        when(chatMessageMapper.inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, true))
                .thenReturn(chatMessage);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);

        chatMessageService.processInternalChatMessage(inputChatMessage, ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken);

        verify(chatMessageMapper).inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, true);
        verify(chatMessageMapper).domainToOutput(chatMessage, true);
        verify(chatEmailNotificationService, never()).addChatMessageToNotificationMap(chatMessage, true);
        verify(chatReadRepository).getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.projects, topicObjectId, "email");
    }

    @Test
    void should_processInternalChatMessage_withTaggedUser() {
        UUID topicObjectId = UUID.randomUUID();
        UUID taggedUser1 = UUID.randomUUID();
        UUID taggedUser2 = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");
        InputChatMessage inputChatMessage = new InputChatMessage("content", Set.of(taggedUser1, taggedUser2));
        ChatMessage chatMessage = ChatMessage.builder().id(UUID.randomUUID().toString()).taggedUsers(Set.of(taggedUser1, taggedUser2)).build();

        when(chatMessageMapper.inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, true))
                .thenReturn(chatMessage);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(chatMessage);

        chatMessageService.processInternalChatMessage(inputChatMessage, ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken);

        verify(chatMessageMapper).inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, true);
        verify(chatMessageMapper).domainToOutput(chatMessage, true);
        verify(chatEmailNotificationService).addChatMessageToNotificationMap(chatMessage, true);
        verify(chatReadRepository).getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.projects, topicObjectId, "email");
    }

    @Test
    void should_processReadChatMessage_ok() {
        UUID topicObjectId = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");

        when(chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(anyBoolean(), any(), any(), any())).thenReturn(Optional.empty());

        chatMessageService.processReadChatMessage(ChatMessageTopic.projects, topicObjectId, chatJwtAuthenticationToken, true);

        verify(chatReadRepository).save(any());
    }

    @Test
    void should_getNotReadMessage_not_project_return_null() {
        UUID topicProjectId = UUID.randomUUID();
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail("email");

        when(collectionApiService.getProjectContext(any())).thenReturn(new ProjectContext(null, null, null));

        NotificationsNewMessage notReadMessage = chatMessageService.getNotReadMessage(topicProjectId, "user@a.fr");

        assertThat(notReadMessage).isNull();
    }

    @Test
    void should_getNotReadMessage_ok() {
        // Given
        UUID topicProjectId = UUID.randomUUID();
        UUID topicRequirementId = UUID.randomUUID();
        UUID topicSubrequirementId = UUID.randomUUID();
        String email = "email";
        ChatJwtAuthenticationTokenTest chatJwtAuthenticationToken = new ChatJwtAuthenticationTokenTest();
        chatJwtAuthenticationToken.setUsername("username");
        chatJwtAuthenticationToken.setEmail(email);

        ChatRead chatRead = new ChatRead(null, email, true, ChatMessageTopic.projects, topicProjectId, LocalDateTime.now().minusHours(2));
        List<ChatMessage> chatMessageInternal = List.of(ChatMessage.builder().topicObjectId(topicProjectId).timestamp(LocalDateTime.now()).id(UUID.randomUUID().toString()).build());
        List<ChatMessage> chatMessageExternalRequirement = List.of(ChatMessage.builder().topicObjectId(topicRequirementId).timestamp(LocalDateTime.now()).id(UUID.randomUUID().toString()).build());
        List<ChatMessage> chatMessageInternalSubrequirement = List.of(ChatMessage.builder().topicObjectId(topicSubrequirementId).timestamp(LocalDateTime.now()).id(UUID.randomUUID().toString()).build());

        Optional<ChatRead> lastReadInternal = Optional.of(chatRead);

        when(collectionApiService.getProjectContext(any())).thenReturn(new ProjectContext(topicProjectId, Set.of(topicRequirementId), Set.of(topicSubrequirementId)));

        when(chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(false, ChatMessageTopic.projects, topicProjectId)).thenReturn(Collections.EMPTY_LIST);
        when(chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(true, ChatMessageTopic.projects, topicProjectId)).thenReturn(chatMessageInternal);
        when(chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(false, ChatMessageTopic.requirements, topicRequirementId)).thenReturn(chatMessageExternalRequirement);
        when(chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(true, ChatMessageTopic.subrequirements, topicSubrequirementId)).thenReturn(chatMessageInternalSubrequirement);
        when(chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.projects, topicProjectId, email)).thenReturn(lastReadInternal);
        when(chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(false, ChatMessageTopic.requirements, topicRequirementId, email)).thenReturn(lastReadInternal);
        when(chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.subrequirements, topicSubrequirementId, email)).thenReturn(lastReadInternal);


        // When
        NotificationsNewMessage notReadMessage = chatMessageService.getNotReadMessage(topicProjectId, email);

        // Then
        assertThat(notReadMessage).isNotNull();
        assertThat(notReadMessage.projectNewMessage().topicId()).isEqualTo(topicProjectId);
        assertThat(notReadMessage.projectNewMessage().internalNewMessage()).isTrue();
        assertThat(notReadMessage.projectNewMessage().externalNewMessage()).isFalse();

        assertThat(notReadMessage.requirementsNewMessage()).hasSize(1);
        NotificationNewMessageProjectLevel notificationsNewMessageRequirement = notReadMessage.requirementsNewMessage().iterator().next();
        assertThat(notificationsNewMessageRequirement.topicId()).isEqualTo(topicRequirementId);
        assertThat(notificationsNewMessageRequirement.externalNewMessage()).isTrue();
        assertThat(notificationsNewMessageRequirement.internalNewMessage()).isFalse();

        assertThat(notReadMessage.subrequirementsNewMessage()).hasSize(1);
        NotificationNewMessageProjectLevel notificationsNewMessageSubrequirement = notReadMessage.subrequirementsNewMessage().iterator().next();
        assertThat(notificationsNewMessageSubrequirement.topicId()).isEqualTo(topicSubrequirementId);
        assertThat(notificationsNewMessageSubrequirement.externalNewMessage()).isFalse();
        assertThat(notificationsNewMessageSubrequirement.internalNewMessage()).isTrue();
    }
}
