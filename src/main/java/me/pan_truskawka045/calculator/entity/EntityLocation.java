package me.pan_truskawka045.calculator.entity;

import org.joml.Vector3d;

public record EntityLocation(Vector3d position, float yaw, float pitch) {
    public EntityLocation {
        position = new Vector3d(position);
    }

    public static EntityLocation at(Vector3d position) {
        return new EntityLocation(position, 0.0f, 0.0f);
    }

    @Override
    public Vector3d position() {
        return new Vector3d(position);
    }

    public EntityLocation withPosition(Vector3d position) {
        return new EntityLocation(position, yaw, pitch);
    }

    public EntityLocation withRotation(float yaw, float pitch) {
        return new EntityLocation(position, yaw, pitch);
    }
}
