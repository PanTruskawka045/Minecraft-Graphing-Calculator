package me.pan_truskawka045.calculator.graph;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Arrays;
import java.util.List;

@Getter
@RequiredArgsConstructor
@Accessors(fluent = true)
public enum GraphColor {
    GREEN("green", "Green", 0x2ECC71),
    FOREST("forest", "Forest", 0x27AE60),
    MINT("mint", "Mint", 0x1ABC9C),
    TEAL("teal", "Teal", 0x16A085),
    SKY("sky", "Sky", 0x38BDF8),
    BLUE("blue", "Blue", 0x3B82F6),
    INDIGO("indigo", "Indigo", 0x6366F1),
    VIOLET("violet", "Violet", 0x8E44AD),
    PURPLE("purple", "Purple", 0x9B59B6),
    ROSE("rose", "Rose", 0xFF5C8A),
    PINK("pink", "Pink", 0xE84393),
    RED("red", "Red", 0xE74C3C),
    CORAL("coral", "Coral", 0xFF7F50),
    ORANGE("orange", "Orange", 0xF39C12),
    AMBER("amber", "Amber", 0xF59E0B),
    GOLD("gold", "Gold", 0xF1C40F),
    SLATE("slate", "Slate", 0x94A3B8),
    WHITE("white", "White", 0xF8FAFC);

    private static final GraphColor DEFAULT = GREEN;

    private final String id;
    private final String displayName;
    private final int rgb;

    public static GraphColor defaultColor() {
        return DEFAULT;
    }

    public static List<GraphColor> basicColors() {
        return Arrays.asList(values());
    }

    public static GraphColor fromHex(String hex) {
        for (GraphColor color : values()) {
            if (color.hex().equalsIgnoreCase(hex)) {
                return color;
            }
        }
        throw new IllegalArgumentException("Unsupported graph color: " + hex);
    }

    public static GraphColor fromId(String id) {
        for (GraphColor color : values()) {
            if (color.id.equalsIgnoreCase(id)) {
                return color;
            }
        }
        throw new IllegalArgumentException("Unsupported graph color: " + id);
    }

    public String hex() {
        return "#%06X".formatted(rgb);
    }
}
