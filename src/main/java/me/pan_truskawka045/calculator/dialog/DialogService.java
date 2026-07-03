package me.pan_truskawka045.calculator.dialog;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.graph.GraphState;
import me.pan_truskawka045.calculator.server.ServerConfig;

@RequiredArgsConstructor
public final class DialogService {
    private final ServerConfig config;
    private final GraphState state;

    public EquationDialog equationDialog() {
        return EquationDialog.graph(state.equation(), state.precision(), config.getMaxPrecision(), state.graphColor());
    }
}
