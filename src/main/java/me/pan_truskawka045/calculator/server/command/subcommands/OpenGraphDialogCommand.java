package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;

@RequiredArgsConstructor
public final class OpenGraphDialogCommand implements GraphCommand {
    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        EquationDialog dialog = runtime.currentEquationDialog();
        runtime.replyWithDialog(player, "Opening graph dialog: " + dialog.equationInitialValue() + " @ " + dialog.precisionInitialValue());
    }
}
