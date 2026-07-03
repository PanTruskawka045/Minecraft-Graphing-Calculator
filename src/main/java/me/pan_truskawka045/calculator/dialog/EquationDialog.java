package me.pan_truskawka045.calculator.dialog;

import me.pan_truskawka045.calculator.graph.GraphColor;

import java.util.List;

public record EquationDialog(
        String title,
        String equationKey,
        String equationLabel,
        String equationInitialValue,
        String precisionKey,
        int precisionInitialValue,
        int minPrecision,
        int maxPrecision,
        int precisionStep,
        String colorKey,
        String colorLabel,
        String colorInitialValue,
        List<ColorOption> colorOptions,
        String submitAction,
        String cancelAction
) {
    public EquationDialog {
        colorOptions = List.copyOf(colorOptions);
    }

    public static EquationDialog graph(String equation, int precision, int maxPrecision, GraphColor color) {
        return new EquationDialog(
                "Graph Function",
                "equation",
                "f(x, z) =",
                equation,
                "precision",
                precision,
                2,
                maxPrecision,
                1,
                "color",
                "Graph Color: ",
                color.id(),
                GraphColor.basicColors().stream()
                        .map(graphColor -> new ColorOption(graphColor.id(), graphColor.displayName(), graphColor.hex()))
                        .toList(),
                "graph_submit",
                "graph_cancel"
        );
    }

    public record ColorOption(String value, String label, String colorHex) {
    }
}
