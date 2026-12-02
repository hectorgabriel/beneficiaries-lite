package mx.com.empresa.backend.infrastructure.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.jboss.logging.Logger;

import lombok.RequiredArgsConstructor;

/** Cualquier error no previsto: el detalle va al log, nunca al cliente. */
@Provider
@RequiredArgsConstructor
public class UnexpectedExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(UnexpectedExceptionMapper.class);

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(Throwable exception) {
        LOG.error("Error inesperado", exception);
        return errors.create(500, "Error interno del servidor");
    }
}
