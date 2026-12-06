package me.pan_truskawka045.calculator.server.command;

import me.pan_truskawka045.calculator.network.connection.Player;

public interface GraphCommand {
    String command();

    void handleCommand(String command, String[] args, Player player);
}
