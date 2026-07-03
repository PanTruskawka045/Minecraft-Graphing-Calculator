package me.pan_truskawka045.calculator.chat;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.graph.GraphState;

@RequiredArgsConstructor
public final class CommandDispatcher {
    private final GraphState state;
    private final String defaultEquation;
    private final int defaultPrecision;
    private final double xMin;
    private final double xMax;
    private final double zMin;
    private final double zMax;
    private final double yMin;
    private final double yMax;

    public CommandDispatcher(GraphState state, String defaultEquation, int defaultPrecision) {
        this(state, defaultEquation, defaultPrecision, -10.0, 10.0, -10.0, 10.0, -10.0, 10.0);
    }

    public CommandResult dispatch(String rawCommand) {
        String command = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
        String[] parts = command.trim().split("\\s+");
        if (parts.length == 0 || !parts[0].equalsIgnoreCase("graph")) {
            return CommandResult.unknown("Unknown command");
        }
        if (parts.length == 1) {
            return CommandResult.dialog("Opening graph dialog");
        }
        return switch (parts[1].toLowerCase()) {
            case "clear" -> {
                yield CommandResult.clear("Graph surface cleared");
            }
            case "reset" ->
                    CommandResult.reset("Graph reset to " + defaultEquation + " at precision " + defaultPrecision,
                            defaultEquation, defaultPrecision);
            case "set" -> set(parts, command);
            case "info" -> CommandResult.message("Equation: " + state.equation()
                                                 + ", precision: " + state.precision()
                                                 + ", xRange: [" + xMin + ", " + xMax + "]"
                                                 + ", zRange: [" + zMin + ", " + zMax + "]"
                                                 + ", yRange: [" + yMin + ", " + yMax + "]");
            case "debug" -> debug(parts);
            default -> CommandResult.unknown("Unknown /graph subcommand");
        };
    }

    private static CommandResult set(String[] parts, String command) {
        if (parts.length < 4) {
            return CommandResult.unknown("Usage: /graph set <precision> <equation>");
        }
        int precision;
        try {
            precision = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            return CommandResult.unknown("Precision must be an integer");
        }
        String marker = "graph set " + parts[2];
        int equationStart = command.toLowerCase().indexOf(marker.toLowerCase());
        String equation = equationStart >= 0 ? command.substring(equationStart + marker.length()).trim() : "";
        if (equation.isEmpty()) {
            return CommandResult.unknown("Equation is required");
        }
        return CommandResult.render(equation, precision);
    }

    private static CommandResult debug(String[] parts) {
        if (parts.length >= 3 && parts[2].equalsIgnoreCase("triangle")) {
            return CommandResult.message("Debug triangle requested");
        }
        if (parts.length >= 3 && parts[2].equalsIgnoreCase("axes")) {
            return CommandResult.message("Debug axes requested");
        }
        if (parts.length >= 3 && parts[2].equalsIgnoreCase("packets")) {
            return CommandResult.message("Debug packet logging requested");
        }
        return CommandResult.unknown("Unknown /graph debug target");
    }
}
