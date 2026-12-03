package mx.com.empresa.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ClabeMaskerTest {

    @Test
    void showsOnlyLastFourDigits() {
        assertEquals("**************9719", ClabeMasker.mask("032180000118359719"));
    }

    @Test
    void hidesShortOrMissingValues() {
        assertEquals("****", ClabeMasker.mask("9719"));
        assertEquals("", ClabeMasker.mask(null));
    }
}
