package me.pan_truskawka045.calculator.network.connection;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record LoginProfile(String name, UUID uuid) {
    public static LoginProfile offline(String name) {
        String cleanName = name == null || name.isBlank() ? "Player" : name;
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + cleanName).getBytes(StandardCharsets.UTF_8));
        return new LoginProfile(cleanName, uuid);
    }
}
