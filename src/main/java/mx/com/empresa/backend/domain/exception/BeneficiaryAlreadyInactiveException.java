package mx.com.empresa.backend.domain.exception;

public class BeneficiaryAlreadyInactiveException extends BusinessException {

    public BeneficiaryAlreadyInactiveException() {
        super(ErrorType.CONFLICT, "El beneficiario ya está inactivo");
    }
}
