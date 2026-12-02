package mx.com.empresa.backend.infrastructure.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Estructura única para todos los errores de la API. */
public record ErrorResponse(String code, String message, LocalDateTime timestamp, List<FieldError> details) {

    public record FieldError(String field, String message) {
    }
}
