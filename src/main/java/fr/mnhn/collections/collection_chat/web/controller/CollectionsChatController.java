package fr.mnhn.collections.collection_chat.web.controller;

import fr.mnhn.collections.collection_chat.business.service.ChatMessageService;
import fr.mnhn.collections.collection_chat.technical.security.keycloak.ChatJwtAuthenticationToken;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.InputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.OutputChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

@Slf4j
@Controller()
@RequiredArgsConstructor
public class CollectionsChatController {

    private final ChatMessageService chatMessageService;

    @SubscribeMapping("/history/{chatTopic}/{topicObjectId}")
    public List<OutputChatMessage> getHistory(@DestinationVariable ChatMessageTopic chatTopic,
                                              @DestinationVariable UUID topicObjectId,
                                              ChatJwtAuthenticationToken user) {
        return chatMessageService.getChatMessagesHistory(chatTopic, topicObjectId, user,false);
    }

    @MessageMapping("/applicant/{chatTopic}/{topicObjectId}")
    @SendTo("/topic/{chatTopic}/{topicObjectId}")
    public OutputChatMessage handleApplicantExternalMessage(@Payload InputChatMessage inputChatMessage,
                                                            @DestinationVariable ChatMessageTopic chatTopic,
                                                            @DestinationVariable UUID topicObjectId,
                                                            ChatJwtAuthenticationToken user) {
        return chatMessageService.processExternalChatMessage(inputChatMessage, chatTopic, topicObjectId, user, true);
    }

    @MessageMapping("/manager/{chatTopic}/{topicObjectId}")
    @SendTo("/topic/{chatTopic}/{topicObjectId}")
    public OutputChatMessage handleManagerExternalMessage(@Payload InputChatMessage inputChatMessage,
                                                          @DestinationVariable ChatMessageTopic chatTopic,
                                                          @DestinationVariable UUID topicObjectId,
                                                          ChatJwtAuthenticationToken user) {
        return chatMessageService.processExternalChatMessage(inputChatMessage, chatTopic, topicObjectId, user, false);
    }

    @SubscribeMapping("/history-internal/{chatTopic}/{topicObjectId}")
    public List<OutputChatMessage> getHistoryInternal(@DestinationVariable ChatMessageTopic chatTopic,
                                                      @DestinationVariable UUID topicObjectId,
                                                      ChatJwtAuthenticationToken user) {
        return chatMessageService.getChatMessagesHistory(chatTopic, topicObjectId, user, true);
    }

    @MessageMapping("/internal/{chatTopic}/{topicObjectId}")
    @SendTo("/topic-internal/{chatTopic}/{topicObjectId}")
    public OutputChatMessage handleInternalMessage(@Payload InputChatMessage inputChatMessage,
                                                   @DestinationVariable ChatMessageTopic chatTopic,
                                                   @DestinationVariable UUID topicObjectId,
                                                   ChatJwtAuthenticationToken user) {
        return chatMessageService.processInternalChatMessage(inputChatMessage, chatTopic, topicObjectId, user);
    }


    @MessageMapping("/read/{chatTopic}/{topicObjectId}")
    public void handleReadMessage(@DestinationVariable ChatMessageTopic chatTopic,
                                  @DestinationVariable UUID topicObjectId,
                                  ChatJwtAuthenticationToken user) {
        chatMessageService.processReadChatMessage(chatTopic, topicObjectId, user, false);
    }

    @MessageMapping("/read-internal/{chatTopic}/{topicObjectId}")
    public void handleReadInternalMessage(@DestinationVariable ChatMessageTopic chatTopic,
                                          @DestinationVariable UUID topicObjectId,
                                          ChatJwtAuthenticationToken user) {
        chatMessageService.processReadChatMessage(chatTopic, topicObjectId, user, true);
    }
}
