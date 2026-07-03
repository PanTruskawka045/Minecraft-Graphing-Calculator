package me.pan_truskawka045.calculator.math;

public record Token(TokenType type, String text, double number, int position) {
    public static Token end(int position) {
        return new Token(TokenType.END, "", Double.NaN, position);
    }
}
