package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;

import java.util.Arrays;

@RequiredArgsConstructor
public final class SetGraphCommand implements GraphCommand {
    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "set";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        if (args.length < 2) {
            runtime.reply(player, "Usage: /graph set <precision> <equation>");
            return;
        }
        int precision;
        try {
            precision = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            runtime.reply(player, "Precision must be an integer");
            return;
        }
        String equation = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
        if (equation.isEmpty()) {
            runtime.reply(player, "Equation is required");
            return;
        }
        try {
            runtime.renderEquationAndQueueUpdateWithTimeout(equation, precision);
            runtime.replyWithSceneChange(player, runtime.renderedMessage(runtime.state().equation(), precision));
        } catch (RuntimeException e) {
            runtime.replyWithDialog(player, "Invalid equation: " + e.getMessage());
        }
    }
}
