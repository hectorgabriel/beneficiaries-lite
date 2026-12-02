package mx.com.empresa.backend.domain.exception;

public class ActiveBeneficiaryLimitException extends BusinessException {

    public ActiveBeneficiaryLimitException(int limit) {
        super(ErrorType.LIMIT_EXCEEDED, "El cliente ya tiene el máximo de " + limit + " beneficiarios activos");
    }
}
