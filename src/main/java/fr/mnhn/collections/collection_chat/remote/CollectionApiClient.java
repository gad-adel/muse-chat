package fr.mnhn.collections.collection_chat.remote;

import fr.mnhn.collections.collection_chat.web.model.ProjectContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

public interface CollectionApiClient {

    @PostExchange("/chat-users/access")
    ResponseEntity<Void> checkChatAccess(@RequestHeader("X-API-KEY") String apiKey,
                                         @RequestBody ChatAccessCheck body);

    @PostExchange("/chat-users/send-notifications")
    void sendEmailNotification(@RequestHeader("X-API-KEY") String apiKey,
                               @RequestBody ChatEmailNotification body);

    @GetExchange("/chat-users/project-context")
    ProjectContext getProjectContext(@RequestHeader("X-API-KEY") String apiKey,
                                     @RequestBody ChatProjectContext body);
}
