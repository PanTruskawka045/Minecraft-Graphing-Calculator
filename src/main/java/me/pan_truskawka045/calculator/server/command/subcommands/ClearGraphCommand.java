package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;

import java.util.List;

@RequiredArgsConstructor
public final class ClearGraphCommand implements GraphCommand {

    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "clear";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        List<Integer> removedIds = runtime.state().surfaceEntityIds();
        runtime.renderer().clearSurface(runtime.state());
        runtime.queueSceneUpdate(removedIds, List.of());
        runtime.persistQuietly();
        runtime.replyWithSceneChange(player, "Graph surface cleared");
    }
}
