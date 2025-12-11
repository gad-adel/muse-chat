package fr.mnhn.collections.collection_chat.web.controller;


import fr.mnhn.collections.collection_chat.business.service.ChatMessageService;
import fr.mnhn.collections.collection_chat.web.model.NotificationsNewMessage;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@AllArgsConstructor
public class NotificationsController {

    private final ChatMessageService chatMessageService;

    @Operation(summary = "Get all objects (project, requirement, subrequirement) with not read message.")
    @GetMapping("messages/{projectId}/not-read")
    public NotificationsNewMessage getNotReadMessage(@PathVariable UUID projectId,
                                                     JwtAuthenticationToken user) {
        return chatMessageService.getNotReadMessage(projectId, user.getTokenAttributes().get("email").toString());
    }
}
