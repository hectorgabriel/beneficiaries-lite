package mx.com.empresa.backend.infrastructure.exception;

import java.util.Comparator;
import java.util.List;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.com.empresa.backend.infrastructure.exception.ErrorResponse.FieldError;

import lombok.RequiredArgsConstructor;

/** Errores de Bean Validation: lista en details cada campo inválido con su mensaje. */
@Provider
@RequiredArgsConstructor
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<FieldError> details = exception.getConstraintViolations().stream()
                .map(violation -> new FieldError(fieldName(violation), violation.getMessage()))
                .sorted(Comparator.comparing(FieldError::field).thenComparing(FieldError::message))
                .toList();
        return errors.create(400, "Datos de entrada inválidos", details);
    }

    /** La ruta llega como "register.request.clabe"; solo interesa el último nodo. */
    private static String fieldName(ConstraintViolation<?> violation) {
        String name = "";
        for (Path.Node node : violation.getPropertyPath()) {
            name = node.getName();
        }
        return name;
    }
}
