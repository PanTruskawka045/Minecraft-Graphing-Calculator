package me.pan_truskawka045.calculator.entity;

import org.joml.Matrix4d;
import org.joml.Vector3d;

import java.util.UUID;

public abstract class DisplayEntity extends Entity {
    private final Matrix4d transform;

    protected DisplayEntity(int entityId, UUID uuid, String type, Vector3d position, Matrix4d transform) {
        this(entityId, uuid, type, EntityLocation.at(position), transform);
    }

    protected DisplayEntity(int entityId, UUID uuid, String type, EntityLocation location, Matrix4d transform) {
        super(entityId, uuid, type, location);
        this.transform = new Matrix4d(transform);
    }

    public Matrix4d transform() {
        return new Matrix4d(transform);
    }
}
