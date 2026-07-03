package me.pan_truskawka045.calculator.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EquationTokenizerTest {
    @Test
    void tokenizesNumbersVariablesFunctionsAndOperators() {
        var tokens = new EquationTokenizer().tokenize("sin(x) + .5*z");
        assertEquals(TokenType.IDENTIFIER, tokens.get(0).type());
        assertEquals(TokenType.NUMBER, tokens.get(5).type());
        assertEquals(0.5, tokens.get(5).number(), 1.0e-9);
    }

    @Test
    void rejectsUnknownCharacters() {
        assertThrows(EquationException.class, () -> new EquationTokenizer().tokenize("x @ z"));
    }

    @Test
    void rejectsTooManyTokens() {
        assertThrows(EquationException.class, () -> new EquationTokenizer(3).tokenize("x + z + 1"));
    }
}
