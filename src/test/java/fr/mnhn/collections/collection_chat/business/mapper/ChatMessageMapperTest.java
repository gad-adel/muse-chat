package fr.mnhn.collections.collection_chat.business.mapper;

import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.InputChatMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class ChatMessageMapperTest {
    @InjectMocks
    private ChatMessageMapper chatMessageMapper;

    @Test
    void should_chatMessageToChatEmailNotification_returnNull() {
        var result = chatMessageMapper.chatMessageToChatEmailNotification(null, null);
        assertThat(result).isNull();
    }

    @Test
    void should_chatMessageToChatEmailNotification_NoTaggedUser() {
        ChatMessage chatMessage = ChatMessage.builder().topic(ChatMessageTopic.requirements).senderEmail("email").topicObjectId(UUID.randomUUID()).internalChat(true).sentByApplicant(false).build();
        var result = chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, null);
        assertThat(result.chatTopic()).isEqualTo(ChatMessageTopic.requirements);
        assertThat(result.topicObjectId()).isEqualTo(chatMessage.getTopicObjectId());
        assertThat(result.internal()).isEqualTo(true);
        assertThat(result.sendByApplicant()).isEqualTo(false);
        assertThat(result.senderEmail()).isEqualTo(chatMessage.getSenderEmail());
        assertThat(result.taggedUser()).isNull();
    }

    @Test
    void should_chatMessageToChatEmailNotification_WithTaggedUser() {
        UUID taggedUserId = UUID.randomUUID();
        ChatMessage chatMessage = ChatMessage.builder().topic(ChatMessageTopic.requirements).senderEmail("email").topicObjectId(UUID.randomUUID()).internalChat(true).sentByApplicant(false).build();
        var result = chatMessageMapper.chatMessageToChatEmailNotification(chatMessage, taggedUserId);
        assertThat(result.chatTopic()).isEqualTo(ChatMessageTopic.requirements);
        assertThat(result.topicObjectId()).isEqualTo(chatMessage.getTopicObjectId());
        assertThat(result.internal()).isEqualTo(true);
        assertThat(result.sendByApplicant()).isEqualTo(false);
        assertThat(result.senderEmail()).isEqualTo(chatMessage.getSenderEmail());
        assertThat(result.taggedUser()).isEqualTo(taggedUserId);
    }

    @Test
    void should_inputToNewDomain_returnNull_IfInputChatMessageIsNull() {
        UUID topicObjectId = UUID.randomUUID();
        var result = chatMessageMapper.inputToNewDomain(null, "emial", "username", topicObjectId, ChatMessageTopic.projects, false, false);
        assertThat(result).isNull();
    }

    @Test
    void should_inputToNewDomain_returnChatMessage() {
        UUID topicObjectId = UUID.randomUUID();
        InputChatMessage inputChatMessage = new InputChatMessage("content", Set.of(UUID.randomUUID()));
        var result = chatMessageMapper.inputToNewDomain(inputChatMessage, "email", "username", topicObjectId, ChatMessageTopic.projects, false, false);
        assertThat(result.getTopic()).isEqualTo(ChatMessageTopic.projects);
        assertThat(result.getId()).isNull();
        assertThat(result.getSenderUsername()).isEqualTo("username");
        assertThat(result.getSenderEmail()).isEqualTo("email");
        assertThat(result.isSentByApplicant()).isEqualTo(false);
        assertThat(result.isInternalChat()).isEqualTo(false);
        assertThat(result.getTopicObjectId()).isEqualTo(topicObjectId);
        assertThat(result.getContent()).isEqualTo(inputChatMessage.content());
        assertThat(result.getTaggedUsers()).hasSize(1);
    }

    @Test
    void should_domainToOutput_returnNull_IfChatMessageIsNull() {
        var result = chatMessageMapper.domainToOutput(null, false);
        assertThat(result).isNull();
    }

    @Test
    void should_domainToOutput_returnOk_ifInternalChat() {
        UUID topicObjectId = UUID.randomUUID();
        var now = LocalDateTime.now();
        ChatMessage chatMessage = ChatMessage.builder()
                .internalChat(true)
                .sentByApplicant(false)
                .topicObjectId(topicObjectId)
                .content("content")
                .senderEmail("email")
                .senderUsername("user")
                .timestamp(now)
                .taggedUsers(Set.of(UUID.randomUUID()))
                .build();
        var result = chatMessageMapper.domainToOutput(chatMessage, true);
        assertThat(result.content()).isEqualTo("content");
        assertThat(result.timestamp()).isEqualTo(now);
        assertThat(result.sentByApplicant()).isEqualTo(false);
        assertThat(result.sender()).isEqualTo(chatMessage.getSenderUsername());
        assertThat(result.taggedUsers()).hasSize(1);
    }

    @Test
    void should_domainToOutput_returnOk_ifNotInternalChat_AndApplicant() {
        UUID topicObjectId = UUID.randomUUID();
        var now = LocalDateTime.now();
        ChatMessage chatMessage = ChatMessage.builder()
                .internalChat(false)
                .sentByApplicant(true)
                .topicObjectId(topicObjectId)
                .content("content")
                .senderEmail("email")
                .senderUsername("user")
                .timestamp(now)
                .build();
        var result = chatMessageMapper.domainToOutput(chatMessage, false);
        assertThat(result.content()).isEqualTo("content");
        assertThat(result.timestamp()).isEqualTo(now);
        assertThat(result.sentByApplicant()).isEqualTo(true);
        assertThat(result.sender()).isEqualTo(chatMessage.getSenderUsername());
        assertThat(result.taggedUsers()).isNull();
    }

    @Test
    void should_domainToOutput_returnOk_ifNotInternalChat_AndManager() {
        UUID topicObjectId = UUID.randomUUID();
        var now = LocalDateTime.now();
        ChatMessage chatMessage = ChatMessage.builder()
                .internalChat(false)
                .sentByApplicant(false)
                .topicObjectId(topicObjectId)
                .content("content")
                .senderEmail("email")
                .senderUsername("user")
                .timestamp(now)
                .build();
        var result = chatMessageMapper.domainToOutput(chatMessage, false);
        assertThat(result.content()).isEqualTo("content");
        assertThat(result.timestamp()).isEqualTo(now);
        assertThat(result.sentByApplicant()).isEqualTo(false);
        assertThat(result.sender()).isNull();
        assertThat(result.taggedUsers()).isNull();
    }
}
