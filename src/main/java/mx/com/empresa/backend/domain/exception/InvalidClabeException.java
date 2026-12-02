package mx.com.empresa.backend.domain.exception;

public class InvalidClabeException extends BusinessException {

    public InvalidClabeException() {
        super(ErrorType.INVALID_DATA, "CLABE inválida");
    }
}
