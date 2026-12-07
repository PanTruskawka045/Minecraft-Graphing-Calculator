package me.pan_truskawka045.calculator.network.connection;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.List;

public record LoginProfile(String name, UUID uuid, List<Property> properties) {
    public LoginProfile {
        properties = List.copyOf(properties);
    }

    public LoginProfile(String name, UUID uuid) {
        this(name, uuid, List.of());
    }

    public static LoginProfile offline(String name) {
        String cleanName = name == null || name.isBlank() ? "Player" : name;
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + cleanName).getBytes(StandardCharsets.UTF_8));
        return new LoginProfile(cleanName, uuid);
    }

    public record Property(String name, String value, String signature) {
    }
}
