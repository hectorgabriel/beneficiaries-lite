package mx.com.empresa.backend.domain.service;

import java.util.regex.Pattern;

/** Valida el formato y el dígito verificador de una CLABE. */
public final class ClabeValidator {

    private static final Pattern FORMAT = Pattern.compile("\\d{18}");
    private static final int[] WEIGHTS = {3, 7, 1};
    private static final int CHECK_DIGIT_INDEX = 17;

    private ClabeValidator() {
    }

    public static boolean isValid(String clabe) {
        if (clabe == null || !FORMAT.matcher(clabe).matches()) {
            return false;
        }
        return digitAt(clabe, CHECK_DIGIT_INDEX) == calculateCheckDigit(clabe);
    }

    private static int calculateCheckDigit(String clabe) {
        int sum = 0;
        for (int i = 0; i < CHECK_DIGIT_INDEX; i++) {
            sum += (digitAt(clabe, i) * WEIGHTS[i % WEIGHTS.length]) % 10;
        }
        return (10 - (sum % 10)) % 10;
    }

    private static int digitAt(String clabe, int index) {
        return clabe.charAt(index) - '0';
    }
}
