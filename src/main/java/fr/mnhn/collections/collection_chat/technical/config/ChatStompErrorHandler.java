package fr.mnhn.collections.collection_chat.technical.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.mnhn.collections.collection_chat.web.error.ApiError;
import fr.mnhn.collections.collection_chat.web.error.ErrorCode;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.socket.messaging.StompSubProtocolErrorHandler;

import java.util.UUID;

public class ChatStompErrorHandler extends StompSubProtocolErrorHandler {

	@Override
	protected Message<byte[]> handleInternal(StompHeaderAccessor errorHeaderAccessor, byte[] errorPayload, Throwable cause, StompHeaderAccessor clientHeaderAccessor) {
		final ApiError apiError = getApiError(cause);
		final ObjectMapper objectMapper = new ObjectMapper();
		final byte[] payload;
		try {
			payload = objectMapper.writeValueAsBytes(apiError);
		} catch (JsonProcessingException e) {
			// Error during serialization, should not happen but fallback to default
			return super.handleInternal(errorHeaderAccessor, errorPayload, cause, clientHeaderAccessor);
		}
		return super.handleInternal(errorHeaderAccessor, payload, cause, clientHeaderAccessor);
	}

	private ApiError getApiError(Throwable cause) {
		final UUID errorUuid = UUID.randomUUID();
		if (cause instanceof InvalidCsrfTokenException) {
			return new ApiError(errorUuid, ErrorCode.INVALID_CSRF);
		}
		if (cause instanceof AccessDeniedException) {
			return new ApiError(errorUuid, ErrorCode.FORBIDDEN);
		}
		if (cause instanceof HttpClientErrorException) {
			final Throwable rootCause = ((HttpClientErrorException) cause).getRootCause();
			return this.getApiError(rootCause);
		}
		if (cause instanceof MessageDeliveryException) {
			final Throwable rootCause = ((MessageDeliveryException) cause).getRootCause();
			return this.getApiError(rootCause);
		}
		return new ApiError(errorUuid, ErrorCode.GEN_TECHNICAL);
	}
}
