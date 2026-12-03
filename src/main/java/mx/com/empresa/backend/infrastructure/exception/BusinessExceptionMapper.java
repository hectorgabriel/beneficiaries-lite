package mx.com.empresa.backend.infrastructure.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.jboss.logging.Logger;

import mx.com.empresa.backend.domain.exception.BusinessException;
import mx.com.empresa.backend.domain.exception.ErrorType;

import lombok.RequiredArgsConstructor;

/** Traduce los errores de negocio a códigos HTTP. */
@Provider
@RequiredArgsConstructor
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    private static final Logger LOG = Logger.getLogger(BusinessExceptionMapper.class);

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(BusinessException exception) {
        int status = statusOf(exception.getType());
        LOG.warnf("Petición rechazada (%d): %s", status, exception.getMessage());
        return errors.create(status, exception.getMessage());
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
