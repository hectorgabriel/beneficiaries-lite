package mx.com.empresa.backend.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateBeneficiaryRequest(

        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "debe tener exactamente 8 dígitos")
        String customerId,

        @NotBlank(message = "es obligatorio")
        @Size(min = 3, max = 30, message = "debe tener entre 3 y 30 caracteres")
        String alias,

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "debe tener máximo 100 caracteres")
        String holderName,

        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "\\d{18}", message = "debe tener exactamente 18 dígitos")
        String clabe,

        @NotNull(message = "es obligatorio")
        @Positive(message = "debe ser mayor a 0")
        @Digits(integer = 15, fraction = 2, message = "debe tener máximo 15 enteros y 2 decimales")
        BigDecimal maxAmount,

        @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+", message = "debe ser un correo válido")
        @Size(max = 254, message = "debe tener máximo 254 caracteres")
        String email) {
}
