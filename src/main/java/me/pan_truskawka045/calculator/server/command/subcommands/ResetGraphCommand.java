package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;

@RequiredArgsConstructor
public final class ResetGraphCommand implements GraphCommand {
    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "reset";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        try {
            runtime.renderEquationAndQueueUpdateWithTimeout(runtime.defaultEquation(), runtime.defaultPrecision());
            runtime.replyWithSceneChange(player, "Graph reset to " + runtime.defaultEquation() + " at precision " + runtime.defaultPrecision());
        } catch (RuntimeException e) {
            runtime.replyWithDialog(player, "Reset failed: " + e.getMessage());
        }
    }
}
