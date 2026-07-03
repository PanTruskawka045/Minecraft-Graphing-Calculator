package me.pan_truskawka045.calculator.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquationParserEvaluatorTest {
    @Test
    void respectsOperatorPrecedence() {
        assertEquals(14.0, eval("2 + 3 * 4", 0, 0), 1.0e-9);
    }

    @Test
    void exponentiationIsRightAssociative() {
        assertEquals(512.0, eval("2^3^2", 0, 0), 1.0e-9);
    }

    @Test
    void evaluatesRequiredExpressions() {
        assertEquals(Math.sin(1.0) * Math.cos(2.0), eval("sin(x) * cos(z)", 1, 2), 1.0e-9);
        assertEquals(13.0, eval("x^2 + z^2", 2, 3), 1.0e-9);
        assertEquals(5.0, eval("sqrt(x*x + z*z)", 3, 4), 1.0e-9);
    }

    @Test
    void reportsBadEquationWithoutCrashing() {
        EquationException exception = assertThrows(EquationException.class, () -> EquationParser.parse("sin(x, z)"));
        assertTrue(exception.getMessage().contains("Invalid argument count"));
    }

    @Test
    void rejectsOverlongExpression() {
        String expression = "x".repeat(EquationParser.MAX_EXPRESSION_LENGTH + 1);

        EquationException exception = assertThrows(EquationException.class, () -> EquationParser.parse(expression));

        assertTrue(exception.getMessage().contains("too long"));
    }

    @Test
    void rejectsTooDeepAst() {
        String expression = "-".repeat(EquationParser.MAX_AST_DEPTH + 1) + "x";

        EquationException exception = assertThrows(EquationException.class, () -> EquationParser.parse(expression));

        assertTrue(exception.getMessage().contains("deeply nested"));
    }

    private static double eval(String expression, double x, double z) {
        var ast = EquationParser.parse(expression);
        return new EquationEvaluator(ast, -1000, 1000).evaluate(x, z);
    }
}
