package me.pan_truskawka045.calculator.network.registry;

import java.util.Map;

public final class BlockStateIds {
    public static final int AIR = 0;

    public static final int WHITE_CONCRETE = 14828;
    public static final int LIME_CONCRETE = 14833;
    public static final int BLUE_CONCRETE = 14839;
    public static final int RED_CONCRETE = 14842;

    private static final Map<String, Integer> IDS = Map.of(
            "minecraft:air", AIR,
            "minecraft:white_concrete", WHITE_CONCRETE,
            "minecraft:lime_concrete", LIME_CONCRETE,
            "minecraft:blue_concrete", BLUE_CONCRETE,
            "minecraft:red_concrete", RED_CONCRETE
    );

    private BlockStateIds() {
    }

    public static int idFor(String blockState) {
        String key = normalize(blockState);
        Integer id = IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unsupported block state: " + blockState);
        }
        return id;
    }

    private static String normalize(String blockState) {
        int propertiesStart = blockState.indexOf('[');
        return propertiesStart >= 0 ? blockState.substring(0, propertiesStart) : blockState;
    }
}
