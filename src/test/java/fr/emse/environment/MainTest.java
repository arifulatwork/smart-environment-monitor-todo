package fr.emse.environment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void shouldRunDemoWithoutFailing() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
