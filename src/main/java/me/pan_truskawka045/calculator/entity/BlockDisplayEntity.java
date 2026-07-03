package me.pan_truskawka045.calculator.entity;

import lombok.Getter;
import lombok.experimental.Accessors;
import org.joml.Matrix4d;
import org.joml.Vector3d;

import java.util.UUID;

@Getter
@Accessors(fluent = true)
public final class BlockDisplayEntity extends DisplayEntity {
    private final String blockState;

    public BlockDisplayEntity(int entityId, UUID uuid, Vector3d position, String blockState, Matrix4d transform) {
        super(entityId, uuid, "minecraft:block_display", position, transform);
        this.blockState = blockState;
    }
}
