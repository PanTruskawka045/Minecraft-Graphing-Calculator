package me.pan_truskawka045.calculator.math;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class EquationParser {
    public static final int MAX_EXPRESSION_LENGTH = 512;
    public static final int MAX_AST_DEPTH = 64;

    private static final Set<String> ONE_ARG = Set.of("sin", "cos", "tan", "sqrt", "abs", "log", "ln", "floor", "ceil");
    private static final Set<String> TWO_ARG = Set.of("min", "max", "pow");

    private final List<Token> tokens;
    private int index;

    private EquationParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public static EquationAst parse(String input) {
        if (input.length() > MAX_EXPRESSION_LENGTH) {
            throw new EquationException("Expression is too long", MAX_EXPRESSION_LENGTH);
        }
        return parse(new EquationTokenizer().tokenize(input));
    }

    public static EquationAst parse(List<Token> tokens) {
        EquationParser parser = new EquationParser(tokens);
        EquationAst ast = parser.expression();
        parser.expect(TokenType.END, "Unexpected trailing token");
        validateDepth(ast);
        return ast;
    }

    private static void validateDepth(EquationAst ast) {
        int depth = depth(ast);
        if (depth > MAX_AST_DEPTH) {
            throw new EquationException("Expression is too deeply nested", ast.position());
        }
    }

    private static int depth(EquationAst ast) {
        return switch (ast) {
            case EquationAst.NumberNode ignored -> 1;
            case EquationAst.VariableNode ignored -> 1;
            case EquationAst.UnaryNode unary -> 1 + depth(unary.operand());
            case EquationAst.BinaryNode binary -> 1 + Math.max(depth(binary.left()), depth(binary.right()));
            case EquationAst.FunctionNode function -> 1 + function.arguments().stream()
                    .mapToInt(EquationParser::depth)
                    .max()
                    .orElse(0);
        };
    }

    private EquationAst expression() {
        return addSub();
    }

    private EquationAst addSub() {
        EquationAst left = mulDiv();
        while (matchOperator("+") || matchOperator("-")) {
            Token op = previous();
            EquationAst right = mulDiv();
            left = new EquationAst.BinaryNode(op.text(), left, right, op.position());
        }
        return left;
    }

    private EquationAst mulDiv() {
        EquationAst left = power();
        while (matchOperator("*") || matchOperator("/")) {
            Token op = previous();
            EquationAst right = power();
            left = new EquationAst.BinaryNode(op.text(), left, right, op.position());
        }
        return left;
    }

    private EquationAst power() {
        EquationAst left = unary();
        if (matchOperator("^")) {
            Token op = previous();
            EquationAst right = power();
            return new EquationAst.BinaryNode(op.text(), left, right, op.position());
        }
        return left;
    }

    private EquationAst unary() {
        if (matchOperator("-")) {
            Token op = previous();
            return new EquationAst.UnaryNode("-", unary(), op.position());
        }
        if (matchOperator("+")) {
            return unary();
        }
        return primary();
    }

    private EquationAst primary() {
        if (match(TokenType.NUMBER)) {
            Token token = previous();
            return new EquationAst.NumberNode(token.number(), token.position());
        }
        if (match(TokenType.IDENTIFIER)) {
            Token id = previous();
            if (match(TokenType.LEFT_PAREN)) {
                List<EquationAst> args = new ArrayList<>();
                if (!check(TokenType.RIGHT_PAREN)) {
                    do {
                        args.add(expression());
                    } while (match(TokenType.COMMA));
                }
                expect(TokenType.RIGHT_PAREN, "Expected ')' after function arguments");
                validateFunction(id, args.size());
                return new EquationAst.FunctionNode(id.text(), List.copyOf(args), id.position());
            }
            return switch (id.text()) {
                case "x", "z", "pi", "e" -> new EquationAst.VariableNode(id.text(), id.position());
                default ->
                        throw new EquationException("Unknown variable or function '" + id.text() + "'", id.position());
            };
        }
        if (match(TokenType.LEFT_PAREN)) {
            EquationAst ast = expression();
            expect(TokenType.RIGHT_PAREN, "Expected ')' after expression");
            return ast;
        }
        throw new EquationException("Expected expression", peek().position());
    }

    private static void validateFunction(Token id, int count) {
        if (ONE_ARG.contains(id.text()) && count == 1) {
            return;
        }
        if (TWO_ARG.contains(id.text()) && count == 2) {
            return;
        }
        if (id.text().equals("clamp") && count == 3) {
            return;
        }
        throw new EquationException("Invalid argument count for function '" + id.text() + "'", id.position());
    }

    private boolean match(TokenType type) {
        if (check(type)) {
            index++;
            return true;
        }
        return false;
    }

    private boolean matchOperator(String operator) {
        if (check(TokenType.OPERATOR) && peek().text().equals(operator)) {
            index++;
            return true;
        }
        return false;
    }

    private void expect(TokenType type, String message) {
        if (!match(type)) {
            throw new EquationException(message, peek().position());
        }
    }

    private boolean check(TokenType type) {
        return peek().type() == type;
    }

    private Token peek() {
        return tokens.get(index);
    }

    private Token previous() {
        return tokens.get(index - 1);
    }
}
