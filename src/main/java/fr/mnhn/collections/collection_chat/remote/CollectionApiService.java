package fr.mnhn.collections.collection_chat.remote;

import fr.mnhn.collections.collection_chat.web.model.ChatMessageTopic;
import fr.mnhn.collections.collection_chat.web.model.ProjectContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.UUID;

@Service
public class CollectionApiService {

    private final CollectionApiClient collectionApiClient;
    private final String apiKey;

    public CollectionApiService(@Value("${api-collection.base-url}") String collectionApiBaseURL,
                                @Value("${api-collection.api-key}") String apiKey) {
        final RestClient restClient = RestClient.builder()
                .baseUrl(collectionApiBaseURL)
                .build();
        final RestClientAdapter adapter = RestClientAdapter.create(restClient);
        final HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        this.collectionApiClient = factory.createClient(CollectionApiClient.class);
        this.apiKey = apiKey;
    }

    public boolean checkCollectionAccess(final ChatMessageTopic topic,
                                         final UUID topicObjectId,
                                         final String user,
                                         final boolean internal) {
        final ChatAccessCheck body = new ChatAccessCheck(
                topic,
                user,
                topicObjectId,
                internal
        );
        final ResponseEntity<Void> response = collectionApiClient.checkChatAccess(this.apiKey, body);

        return response.getStatusCode().is2xxSuccessful();
    }

    public void sendChatEmailNotification(final ChatEmailNotification chatEmailNotification) {
        collectionApiClient.sendEmailNotification(this.apiKey, chatEmailNotification);
    }

    public ProjectContext getProjectContext(final ChatProjectContext chatProjectContext) {
        return collectionApiClient.getProjectContext(this.apiKey, chatProjectContext);
    }
}
