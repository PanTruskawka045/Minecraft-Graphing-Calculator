package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.graph.GraphSettings;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;

@RequiredArgsConstructor
public final class InfoGraphCommand implements GraphCommand {
    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "info";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        GraphSettings settings = runtime.settings();
        runtime.persistQuietly();
        runtime.reply(player, "Equation: " + runtime.state().equation()
                                     + ", precision: " + runtime.state().precision()
                                     + ", xRange: [" + settings.xMin() + ", " + settings.xMax() + "]"
                                     + ", zRange: [" + settings.zMin() + ", " + settings.zMax() + "]"
                                     + ", yRange: [" + settings.yMin() + ", " + settings.yMax() + "]");
    }
}
