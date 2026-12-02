package mx.com.empresa.backend.infrastructure.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import lombok.RequiredArgsConstructor;

/** Errores HTTP del framework: ruta inexistente, método no permitido, JSON mal formado, etc. */
@Provider
@RequiredArgsConstructor
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    private final ErrorResponseFactory errors;

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse().getStatus();
        return errors.create(status, messageFor(status));
    }

    private static String messageFor(int status) {
        return switch (status) {
            case 400 -> "La petición no es válida";
            case 404 -> "Recurso no encontrado";
            case 405 -> "Método no permitido";
            case 406 -> "Formato de respuesta no soportado";
            case 415 -> "El contenido debe ser application/json";
            default -> "No se pudo procesar la petición";
        };
    }
}
