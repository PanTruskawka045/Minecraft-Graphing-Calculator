package me.pan_truskawka045.calculator.dialog;

import me.pan_truskawka045.calculator.graph.GraphColor;

import java.util.Map;

public final class DialogResponseParser {
    private DialogResponseParser() {
    }

    public static DialogResponse parse(Map<String, String> payload) {
        String action = payload.getOrDefault("action", "");
        if (action.equals("graph_cancel")) {
            return new DialogResponse.Cancel();
        }
        if (!action.equals("graph_submit")) {
            throw new IllegalArgumentException("Unsupported dialog action: " + action);
        }
        String equation = payload.getOrDefault("equation", "").trim();
        if (equation.isEmpty()) {
            throw new IllegalArgumentException("Equation is required");
        }
        int precision;
        try {
            precision = Integer.parseInt(payload.getOrDefault("precision", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Precision must be an integer", e);
        }
        GraphColor color = GraphColor.fromId(payload.getOrDefault("color", GraphColor.defaultColor().id()));
        return new DialogResponse.Submit(equation, precision, color);
    }
}
