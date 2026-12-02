package mx.com.empresa.backend.domain.exception;

/** Categoría de un error de negocio. Cada adaptador decide cómo representarla (p. ej. un código HTTP). */
public enum ErrorType {
    INVALID_DATA,
    NOT_FOUND,
    CONFLICT,
    LIMIT_EXCEEDED
}
