package mx.com.empresa.backend.infrastructure.exception;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import mx.com.empresa.backend.infrastructure.exception.ErrorResponse.FieldError;

import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ErrorResponseFactory {

    private static final String CODE_PREFIX = "BEN-";

    private final Clock clock;

    public Response create(int status, String message) {
        return create(status, message, List.of());
    }

    public Response create(int status, String message, List<FieldError> details) {
        LocalDateTime timestamp = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(CODE_PREFIX + status, message, timestamp, details))
                .build();
    }
}
