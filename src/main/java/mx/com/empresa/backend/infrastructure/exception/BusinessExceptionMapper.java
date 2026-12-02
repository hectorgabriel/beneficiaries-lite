package mx.com.empresa.backend.infrastructure.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.com.empresa.backend.domain.exception.BusinessException;
import mx.com.empresa.backend.domain.exception.ErrorType;

import lombok.RequiredArgsConstructor;

/** Traduce los errores de negocio a códigos HTTP. */
@Provider
@RequiredArgsConstructor
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(BusinessException exception) {
        return errors.create(statusOf(exception.getType()), exception.getMessage());
    }

    private static int statusOf(ErrorType type) {
        return switch (type) {
            case INVALID_DATA -> 400;
            case NOT_FOUND -> 404;
            case CONFLICT -> 409;
            case LIMIT_EXCEEDED -> 422;
        };
    }
}
