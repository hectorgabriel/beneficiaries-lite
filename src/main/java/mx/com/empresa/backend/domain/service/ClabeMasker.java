package mx.com.empresa.backend.domain.service;

/** Oculta la CLABE, salvo los últimos 4 dígitos, para poder escribirla en los logs. */
public final class ClabeMasker {

    private static final int VISIBLE_DIGITS = 4;

    private ClabeMasker() {
    }

    public static String mask(String clabe) {
        if (clabe == null) {
            return "";
        }
        int hidden = clabe.length() - VISIBLE_DIGITS;
        if (hidden <= 0) {
            return "*".repeat(clabe.length());
        }
        return "*".repeat(hidden) + clabe.substring(hidden);
    }
}
