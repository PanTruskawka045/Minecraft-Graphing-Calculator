package me.pan_truskawka045.calculator.math;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public class EquationException extends RuntimeException {
    private final int position;

    public EquationException(String message, int position) {
        super(message + " at position " + position);
        this.position = position;
    }
}
