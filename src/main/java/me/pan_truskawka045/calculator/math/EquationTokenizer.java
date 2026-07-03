package me.pan_truskawka045.calculator.math;

import java.util.ArrayList;
import java.util.List;

public final class EquationTokenizer {
    private final int maxTokens;

    public EquationTokenizer() {
        this(512);
    }

    public EquationTokenizer(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (Character.isDigit(c) || c == '.') {
                int start = i;
                boolean dot = false;
                while (i < input.length()) {
                    char n = input.charAt(i);
                    if (n == '.') {
                        if (dot) {
                            break;
                        }
                        dot = true;
                        i++;
                    } else if (Character.isDigit(n)) {
                        i++;
                    } else {
                        break;
                    }
                }
                String text = input.substring(start, i);
                if (text.equals(".")) {
                    throw new EquationException("Expected digit after decimal point", start);
                }
                tokens.add(new Token(TokenType.NUMBER, text, Double.parseDouble(text), start));
            } else if (Character.isLetter(c)) {
                int start = i;
                i++;
                while (i < input.length() && Character.isLetterOrDigit(input.charAt(i))) {
                    i++;
                }
                tokens.add(new Token(TokenType.IDENTIFIER, input.substring(start, i).toLowerCase(), Double.NaN, start));
            } else if ("+-*/^".indexOf(c) >= 0) {
                tokens.add(new Token(TokenType.OPERATOR, Character.toString(c), Double.NaN, i++));
            } else if (c == '(') {
                tokens.add(new Token(TokenType.LEFT_PAREN, "(", Double.NaN, i++));
            } else if (c == ')') {
                tokens.add(new Token(TokenType.RIGHT_PAREN, ")", Double.NaN, i++));
            } else if (c == ',') {
                tokens.add(new Token(TokenType.COMMA, ",", Double.NaN, i++));
            } else {
                throw new EquationException("Unknown character '" + c + "'", i);
            }
            if (tokens.size() > maxTokens) {
                throw new EquationException("Expression has too many tokens", i);
            }
        }
        tokens.add(Token.end(input.length()));
        return tokens;
    }
}
