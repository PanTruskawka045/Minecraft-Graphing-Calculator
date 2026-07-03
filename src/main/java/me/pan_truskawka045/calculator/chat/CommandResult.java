package me.pan_truskawka045.calculator.chat;

public record CommandResult(
        boolean handled,
        boolean openDialog,
        boolean clearSurface,
        boolean resetGraph,
        boolean sceneChanged,
        String message,
        String equation,
        int precision
) {
    public static CommandResult message(String message) {
        return new CommandResult(true, false, false, false, false, message, null, -1);
    }

    public static CommandResult sceneChanged(String message) {
        return new CommandResult(true, false, false, false, true, message, null, -1);
    }

    public static CommandResult dialog(String message) {
        return new CommandResult(true, true, false, false, false, message, null, -1);
    }

    public static CommandResult clear(String message) {
        return new CommandResult(true, false, true, false, true, message, null, -1);
    }

    public static CommandResult reset(String message, String equation, int precision) {
        return new CommandResult(true, false, false, true, true, message, equation, precision);
    }

    public static CommandResult render(String equation, int precision) {
        return new CommandResult(true, false, false, false, false, "Rendering graph: " + equation + " at precision " + precision, equation, precision);
    }

    public static CommandResult unknown(String message) {
        return new CommandResult(false, false, false, false, false, message, null, -1);
    }
}
