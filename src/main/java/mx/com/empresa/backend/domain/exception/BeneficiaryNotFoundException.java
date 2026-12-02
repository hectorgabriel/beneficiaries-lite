package mx.com.empresa.backend.domain.exception;

public class BeneficiaryNotFoundException extends BusinessException {

    public BeneficiaryNotFoundException(Long id) {
        super(ErrorType.NOT_FOUND, "No existe el beneficiario con id " + id);
    }
}
