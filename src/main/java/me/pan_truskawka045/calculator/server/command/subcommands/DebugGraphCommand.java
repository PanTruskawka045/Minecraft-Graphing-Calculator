package me.pan_truskawka045.calculator.server.command.subcommands;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.command.GraphCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RequiredArgsConstructor
public final class DebugGraphCommand implements GraphCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger(DebugGraphCommand.class);

    private final GraphRuntime runtime;

    @Override
    public String command() {
        return "debug";
    }

    @Override
    public void handleCommand(String command, String[] args, Player player) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("triangle")) {
            renderTriangle(player);
            return;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("axes")) {
            runtime.reply(player, "Debug axes requested");
            if (player != null) {
                player.refreshCurrentSceneLater();
            }
            return;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("packets")) {
            runtime.reply(player, "Debug packet logging requested");
            if (player != null) {
                player.sendMessageLater(player.packetDebugReport());
            }
            return;
        }
        runtime.reply(player, "Unknown /graph debug target");
    }

    private void renderTriangle(Player player) {
        List<Integer> removedIds = runtime.state().surfaceEntityIds();
        List<Entity> displays = runtime.renderer().renderDebugTriangle(runtime.state(), runtime.settings());
        LOGGER.info("Rendered debug triangle: displayEntities={}", displays.size());
        runtime.queueSceneUpdate(removedIds, runtime.state().surfaceEntityIds());
        runtime.persistQuietly();
        runtime.replyWithSceneChange(player, "Debug triangle rendered");
    }
}
