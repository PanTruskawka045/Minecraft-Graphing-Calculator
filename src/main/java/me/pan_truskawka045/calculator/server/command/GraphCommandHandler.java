package me.pan_truskawka045.calculator.server.command;

import me.pan_truskawka045.calculator.network.connection.Player;
import me.pan_truskawka045.calculator.server.*;
import me.pan_truskawka045.calculator.server.command.subcommands.ClearGraphCommand;
import me.pan_truskawka045.calculator.server.command.subcommands.DebugGraphCommand;
import me.pan_truskawka045.calculator.server.command.subcommands.InfoGraphCommand;
import me.pan_truskawka045.calculator.server.command.subcommands.OpenGraphDialogCommand;
import me.pan_truskawka045.calculator.server.command.subcommands.ResetGraphCommand;
import me.pan_truskawka045.calculator.server.command.subcommands.SetGraphCommand;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class GraphCommandHandler {
    private final GraphRuntime runtime;
    private final Map<String, GraphCommand> commands = new HashMap<>();

    public GraphCommandHandler(GraphRuntime runtime) {
        this.runtime = runtime;
        register(new OpenGraphDialogCommand(runtime));
        register(new ClearGraphCommand(runtime));
        register(new ResetGraphCommand(runtime));
        register(new SetGraphCommand(runtime));
        register(new InfoGraphCommand(runtime));
        register(new DebugGraphCommand(runtime));
    }

    public void handle(String rawCommand, Player player) {
        ParsedCommand parsed = parse(rawCommand);
        if (!parsed.root().equalsIgnoreCase("graph")) {
            runtime.reply(player, "Unknown command");
            return;
        }
        GraphCommand command = commands.get(parsed.command().toLowerCase());
        if (command == null) {
            runtime.reply(player, "Unknown /graph subcommand");
            return;
        }
        try {
            command.handleCommand(parsed.command(), parsed.args(), player);
        } catch (RuntimeException e) {
            runtime.reply(player, "Command failed: " + e.getMessage());
        }
    }

    private void register(GraphCommand command) {
        commands.put(command.command().toLowerCase(), command);
    }

    private static ParsedCommand parse(String rawCommand) {
        String withoutSlash = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
        String[] parts = withoutSlash.trim().isEmpty() ? new String[0] : withoutSlash.trim().split("\\s+");
        if (parts.length == 0) {
            return new ParsedCommand("", "", new String[0]);
        }
        if (parts.length == 1) {
            return new ParsedCommand(parts[0], "", new String[0]);
        }
        return new ParsedCommand(parts[0], parts[1], Arrays.copyOfRange(parts, 2, parts.length));
    }

    private record ParsedCommand(String root, String command, String[] args) {
    }
}
