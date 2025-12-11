package fr.mnhn.collections.collection_chat.web.error;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.UUID;

@ControllerAdvice
@Slf4j
public class WebSocketExceptionHandler {

	@MessageExceptionHandler(InvalidCsrfTokenException.class)
	public ApiError invalidCsrfTokenExceptionOccurred(final InvalidCsrfTokenException invalidCsrfTokenException) {
		final UUID errorUUID = getErrorUUID();
		log.error("[{}] InvalidCsrfTokenException error : ", errorUUID, invalidCsrfTokenException);
		return new ApiError(errorUUID, ErrorCode.FORBIDDEN);
	}

	@MessageExceptionHandler(AccessDeniedException.class)
	public ApiError accessDeniedExceptionOccurred(final AccessDeniedException accessDeniedException) {
		final UUID errorUUID = getErrorUUID();
		log.error("[{}] AccessDeniedException error : ", errorUUID, accessDeniedException);
		return new ApiError(errorUUID, ErrorCode.FORBIDDEN);
	}

	@MessageExceptionHandler(Exception.class)
	public ApiError unknownExceptionOccurred(final Exception exception) {
		final UUID errorUUID = getErrorUUID();
		log.error("[{}] Unexpected error", errorUUID, exception);
		return new ApiError(errorUUID, ErrorCode.GEN_TECHNICAL);
	}

	private UUID getErrorUUID() {
		return UUID.randomUUID();
	}

}
