package me.pan_truskawka045.calculator.entity;

import lombok.Getter;
import lombok.experimental.Accessors;
import org.joml.Matrix4d;
import org.joml.Vector3d;

import java.util.UUID;

@Getter
@Accessors(fluent = true)
public final class TextDisplayEntity extends DisplayEntity {
    public static final int BILLBOARD_FIXED = 0;
    public static final int BILLBOARD_CENTER = 3;

    private final String text;
    private final int backgroundArgb;
    private final int textOpacity;
    private final Integer textColorRgb;
    private final int styleFlags;
    private final int billboard;

    public TextDisplayEntity(int entityId, UUID uuid, Vector3d position, String text, int backgroundArgb, Matrix4d transform) {
        this(entityId, uuid, position, text, backgroundArgb, 255, null, 0, transform);
    }

    public TextDisplayEntity(int entityId, UUID uuid, Vector3d position, String text, int backgroundArgb, int textOpacity, Matrix4d transform) {
        this(entityId, uuid, position, text, backgroundArgb, textOpacity, null, 0, transform);
    }

    public TextDisplayEntity(
            int entityId,
            UUID uuid,
            Vector3d position,
            String text,
            int backgroundArgb,
            int textOpacity,
            Integer textColorRgb,
            Matrix4d transform
    ) {
        this(entityId, uuid, position, text, backgroundArgb, textOpacity, textColorRgb, 0, transform);
    }

    public TextDisplayEntity(
            int entityId,
            UUID uuid,
            Vector3d position,
            String text,
            int backgroundArgb,
            int textOpacity,
            Integer textColorRgb,
            int styleFlags,
            Matrix4d transform
    ) {
        this(entityId, uuid, position, text, backgroundArgb, textOpacity, textColorRgb, styleFlags, BILLBOARD_FIXED, transform);
    }

    public TextDisplayEntity(
            int entityId,
            UUID uuid,
            Vector3d position,
            String text,
            int backgroundArgb,
            int textOpacity,
            Integer textColorRgb,
            int styleFlags,
            int billboard,
            Matrix4d transform
    ) {
        super(entityId, uuid, "minecraft:text_display", absolutePosition(position, transform), zeroOffsetTransform(transform));
        this.text = text;
        this.backgroundArgb = backgroundArgb;
        this.textOpacity = Math.max(0, Math.min(255, textOpacity));
        this.textColorRgb = textColorRgb == null ? null : textColorRgb & 0xFFFFFF;
        this.styleFlags = styleFlags & 0xFF;
        this.billboard = billboard & 0xFF;
    }

    private static Vector3d absolutePosition(Vector3d position, Matrix4d transform) {
        Vector3d translation = transform.getTranslation(new Vector3d());
        return new Vector3d(position).add(translation);
    }

    private static Matrix4d zeroOffsetTransform(Matrix4d transform) {
        return new Matrix4d(transform).setTranslation(0.0, 0.0, 0.0);
    }
}
