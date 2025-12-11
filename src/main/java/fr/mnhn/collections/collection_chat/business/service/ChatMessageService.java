package fr.mnhn.collections.collection_chat.business.service;

import fr.mnhn.collections.collection_chat.business.mapper.ChatMessageMapper;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatMessage;
import fr.mnhn.collections.collection_chat.persistence.entity.ChatRead;
import fr.mnhn.collections.collection_chat.persistence.repository.ChatMessageRepository;
import fr.mnhn.collections.collection_chat.persistence.repository.ChatReadRepository;
import fr.mnhn.collections.collection_chat.remote.ChatProjectContext;
import fr.mnhn.collections.collection_chat.remote.CollectionApiService;
import fr.mnhn.collections.collection_chat.technical.security.keycloak.ChatJwtAuthenticationToken;
import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.InputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.NotificationNewMessageProjectLevel;
import fr.mnhn.collections.collection_chat.web.model.NotificationsNewMessage;
import fr.mnhn.collections.collection_chat.web.model.OutputChatMessage;
import fr.mnhn.collections.collection_chat.web.model.ProjectContext;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessageService {

    private final CollectionApiService collectionApiService;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatReadRepository chatReadRepository;
    private final ChatEmailNotificationService chatEmailNotificationService;
    private final ChatMessageMapper chatMessageMapper;

    /**
     * Get messages history for specific chat.
     *
     * @param topic         {@link ChatMessageTopic}
     * @param topicObjectId topic object (project or subrequirement} id {@link UUID}
     * @param internalChat  internal chat or not
     * @return List of {@link OutputChatMessage}
     */
    public final List<OutputChatMessage> getChatMessagesHistory(final ChatMessageTopic topic,
                                                                final UUID topicObjectId,
                                                                final ChatJwtAuthenticationToken user,
                                                                final boolean internalChat) {
        final List<ChatMessage> history = this.chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampAsc(internalChat, topic, topicObjectId);
        this.processReadChatMessage(topic, topicObjectId, user, internalChat);
        return history.stream()
                .map(message -> this.chatMessageMapper.domainToOutput(message, internalChat))
                .toList();
    }

    /**
     * Save and map message for external chat (applicant - managers).
     *
     * @param inputChatMessage {@link InputChatMessage}
     * @param chatTopic        {@link ChatMessageTopic}
     * @param projectObjectId  topic object (project or subrequirement} id {@link UUID}
     * @param user             connected user principal {@link ChatJwtAuthenticationToken}
     * @param isApplicant      connected user is applicant
     * @return {@link OutputChatMessage} to send back to topic
     */
    public final OutputChatMessage processExternalChatMessage(final InputChatMessage inputChatMessage,
                                                              final ChatMessageTopic chatTopic,
                                                              final UUID projectObjectId,
                                                              final ChatJwtAuthenticationToken user,
                                                              final boolean isApplicant) {
        final ChatMessage chatMessage = this.chatMessageMapper.inputToNewDomain(
                inputChatMessage,
                user.getEmail(),
                user.getUsername(),
                projectObjectId,
                chatTopic,
                isApplicant,
                false
        );

        final ChatMessage saved = chatMessageRepository.save(chatMessage);
        chatEmailNotificationService.addChatMessageToNotificationMap(chatMessage, false);

        processReadChatMessage(chatTopic, projectObjectId, user, false);

        return this.chatMessageMapper.domainToOutput(saved, false);
    }

    /**
     * Save and map message for internal chat (managers - managers).
     *
     * @param inputChatMessage {@link InputChatMessage}
     * @param chatTopic        {@link ChatMessageTopic}
     * @param projectObjectId  topic object (project or subrequirement} id {@link UUID}
     * @param user             connected user principal {@link ChatJwtAuthenticationToken}
     * @return {@link OutputChatMessage} to send back to topic
     */
    public OutputChatMessage processInternalChatMessage(final InputChatMessage inputChatMessage,
                                                        final ChatMessageTopic chatTopic,
                                                        final UUID projectObjectId,
                                                        final ChatJwtAuthenticationToken user) {
        final ChatMessage chatMessage = this.chatMessageMapper.inputToNewDomain(
                inputChatMessage,
                user.getEmail(),
                user.getUsername(),
                projectObjectId,
                chatTopic,
                false,
                true
        );
        final ChatMessage saved = this.chatMessageRepository.save(chatMessage);
        // we will only notify the tagged user for an internal chat
        if (saved.getTaggedUsers() != null && !saved.getTaggedUsers().isEmpty()) {
            chatEmailNotificationService.addChatMessageToNotificationMap(chatMessage, true);
        }

        processReadChatMessage(chatTopic, projectObjectId, user, true);

        return this.chatMessageMapper.domainToOutput(saved, true);
    }

    /**
     * Set the user have read a chat on topicId
     *
     * @param chatTopic     {@link ChatMessageTopic}
     * @param topicObjectId topic object (project or requirement or subrequirement} id {@link UUID}
     * @param user          connected user principal {@link ChatJwtAuthenticationToken}
     * @param internalChat  internal chat or not
     */
    public void processReadChatMessage(final ChatMessageTopic chatTopic,
                                       final UUID topicObjectId,
                                       final ChatJwtAuthenticationToken user,
                                       final boolean internalChat) {
        Optional<ChatRead> chatRead = chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(internalChat, chatTopic, topicObjectId, user.getEmail());

        // If exists, only update timestamp of last view.
        // If not exists, create
        if (chatRead.isPresent()) {
            ChatRead chatReadToUpdate = chatRead.get();
            chatReadToUpdate.setTimestamp(LocalDateTime.now());
            this.chatReadRepository.save(chatReadToUpdate);
        } else {
            final ChatRead newChatRead = new ChatRead(null,
                    user.getEmail(),
                    internalChat,
                    chatTopic,
                    topicObjectId,
                    LocalDateTime.now());
            chatReadRepository.save(newChatRead);
        }
    }

    /**
     * Get element with new messages not read
     *
     * @param projectId topic object (project) id {@link UUID}
     * @param userEmail connected user mail
     * @return {@link NotificationsNewMessage} the elements with new messages
     */
    public NotificationsNewMessage getNotReadMessage(@NonNull final UUID projectId,
                                                     final String userEmail) {
        ProjectContext projectContext = collectionApiService.getProjectContext(new ChatProjectContext(projectId, userEmail));

        if (projectContext.projectId() != null) {
            NotificationNewMessageProjectLevel projectNotification = getProjectNotifications(projectId, userEmail);
            Set<NotificationNewMessageProjectLevel> requirementsNotifications = getRequirementNotifications(projectContext.requirementsId(), userEmail);
            Set<NotificationNewMessageProjectLevel> subrequirementsNotifications = projectContext.subrequirementsIds() != null ? getSubrequirementNotifications(projectContext.subrequirementsIds(), userEmail) : Collections.emptySet();
            return new NotificationsNewMessage(projectNotification, requirementsNotifications, subrequirementsNotifications);
        }
        return null;
    }

    private NotificationNewMessageProjectLevel getProjectNotifications(UUID projectId, String userEmail) {
        // Project chat can be internal or external
        boolean newMessageInternal = false;
        boolean newMessageExternal = false;

        List<ChatMessage> chatMessageInternal = chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(true, ChatMessageTopic.projects, projectId);
        List<ChatMessage> chatMessageExternal = chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(false, ChatMessageTopic.projects, projectId);

        if (!chatMessageInternal.isEmpty()) {
            Optional<ChatRead> lastReadInternal = chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.projects, projectId, userEmail);
            if (lastReadInternal.isPresent()) {
                if (chatMessageInternal.getFirst().getTimestamp().isAfter(lastReadInternal.get().getTimestamp())) {
                    newMessageInternal = true;
                }
            } else {
                // The chat has never been read, but contains messages.
                newMessageInternal = true;
            }
        }

        if (!chatMessageExternal.isEmpty()) {
            Optional<ChatRead> lastReadExternal = chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(false, ChatMessageTopic.projects, projectId, userEmail);
            if (lastReadExternal.isPresent()) {
                if (chatMessageExternal.getFirst().getTimestamp().isAfter(lastReadExternal.get().getTimestamp())) {
                    newMessageExternal = true;
                }
            } else {
                // The chat has never been read, but contains messages.
                newMessageExternal = true;
            }
        }

        return new NotificationNewMessageProjectLevel(projectId, newMessageInternal, newMessageExternal);
    }

    private Set<NotificationNewMessageProjectLevel> getRequirementNotifications(Set<UUID> requirementsIds, String userEmail) {
        // Requirement chat can be only external

        Set<NotificationNewMessageProjectLevel> notificationNewMessages = new HashSet<>();
        requirementsIds.forEach(requirementId -> {
            List<ChatMessage> chatMessageExternal = chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(false, ChatMessageTopic.requirements, requirementId);

            if (!chatMessageExternal.isEmpty()) {
                Optional<ChatRead> lastReadExternal = chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(false, ChatMessageTopic.requirements, requirementId, userEmail);

                if (lastReadExternal.isPresent()) {
                    if (chatMessageExternal.getFirst().getTimestamp().isAfter(lastReadExternal.get().getTimestamp())) {
                        notificationNewMessages.add(new NotificationNewMessageProjectLevel(requirementId, false, true));
                    }
                } else {
                    // The chat has never been read, but contains messages.
                    notificationNewMessages.add(new NotificationNewMessageProjectLevel(requirementId, false, true));
                }
            }
        });

        return notificationNewMessages;
    }

    private Set<NotificationNewMessageProjectLevel> getSubrequirementNotifications(Set<UUID> subrequirementsIds, String userEmail) {
        // Subrequirement chat can be only internal

        Set<NotificationNewMessageProjectLevel> notificationNewMessages = new HashSet<>();
        subrequirementsIds.forEach(subrequirementId -> {
            List<ChatMessage> chatMessageExternal = chatMessageRepository.findByInternalChatAndTopicAndTopicObjectIdOrderByTimestampDesc(true, ChatMessageTopic.subrequirements, subrequirementId);

            if (!chatMessageExternal.isEmpty()) {
                Optional<ChatRead> lastReadExternal = chatReadRepository.getByInternalChatAndTopicAndTopicObjectIdAndReaderEmailOrderByTimestampDesc(true, ChatMessageTopic.subrequirements, subrequirementId, userEmail);

                if (lastReadExternal.isPresent()) {
                    if (chatMessageExternal.getFirst().getTimestamp().isAfter(lastReadExternal.get().getTimestamp())) {
                        notificationNewMessages.add(new NotificationNewMessageProjectLevel(subrequirementId, true, false));
                    }
                } else {
                    // The chat has never been read, but contains messages.
                    notificationNewMessages.add(new NotificationNewMessageProjectLevel(subrequirementId, true, false));
                }
            }
        });

        return notificationNewMessages;
    }
}
