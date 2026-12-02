package mx.com.empresa.backend.domain.exception;

import lombok.Getter;

@Getter
public abstract class BusinessException extends RuntimeException {

    private final ErrorType type;

    protected BusinessException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }
}
