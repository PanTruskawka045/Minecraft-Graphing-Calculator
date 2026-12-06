package me.pan_truskawka045.calculator.network.registry;

import java.util.Map;

public final class EntityTypeIds {

    public static final int BLOCK_DISPLAY = 15;
    public static final int PLAYER = 155;
    public static final int TEXT_DISPLAY = 131;

    private static final Map<String, Integer> IDS = Map.of(
            "minecraft:block_display", BLOCK_DISPLAY,
            "minecraft:player", PLAYER,
            "minecraft:text_display", TEXT_DISPLAY
    );

    private EntityTypeIds() {
    }

    public static int idFor(String type) {
        Integer id = IDS.get(type);
        if (id == null) {
            throw new IllegalArgumentException("Unsupported entity type: " + type);
        }
        return id;
    }
}
