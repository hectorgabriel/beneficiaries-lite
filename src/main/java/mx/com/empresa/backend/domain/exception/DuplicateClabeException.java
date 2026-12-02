package mx.com.empresa.backend.domain.exception;

public class DuplicateClabeException extends BusinessException {

    public DuplicateClabeException() {
        super(ErrorType.CONFLICT, "La CLABE ya está registrada para este cliente");
    }
}
