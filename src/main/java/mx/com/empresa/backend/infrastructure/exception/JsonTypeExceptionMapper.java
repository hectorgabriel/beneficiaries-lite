package mx.com.empresa.backend.infrastructure.exception;

import java.util.List;
import java.util.Objects;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import mx.com.empresa.backend.infrastructure.exception.ErrorResponse.FieldError;

import lombok.RequiredArgsConstructor;

/**
 * JSON bien formado pero con un tipo incorrecto, p. ej. texto en maxAmount.
 * Reemplaza al mapper de Quarkus, que responde 400 sin cuerpo.
 */
@Provider
@RequiredArgsConstructor
public class JsonTypeExceptionMapper implements ExceptionMapper<MismatchedInputException> {

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(MismatchedInputException exception) {
        List<FieldError> details = exception.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(Objects::nonNull)
                .map(field -> new FieldError(field, "tiene un tipo de dato incorrecto"))
                .toList();
        return errors.create(400, "Datos de entrada inválidos", details);
    }
}
