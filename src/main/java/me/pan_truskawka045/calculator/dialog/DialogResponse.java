package me.pan_truskawka045.calculator.dialog;

import me.pan_truskawka045.calculator.graph.GraphColor;

public sealed interface DialogResponse permits DialogResponse.Submit, DialogResponse.Cancel {
    record Submit(String equation, int precision, GraphColor color) implements DialogResponse {
    }

    record Cancel() implements DialogResponse {
    }
}
