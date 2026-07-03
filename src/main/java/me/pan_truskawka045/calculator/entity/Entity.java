package me.pan_truskawka045.calculator.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.joml.Vector3d;

import java.util.UUID;

@Getter
@Accessors(fluent = true)
public abstract class Entity {

    private final int entityId;
    private final UUID uuid;
    private final String type;
    @Setter
    private EntityLocation location;

    protected Entity(int entityId, UUID uuid, String type, Vector3d position, float yaw, float pitch) {
        this(entityId, uuid, type, new EntityLocation(position, yaw, pitch));
    }

    protected Entity(int entityId, UUID uuid, String type, EntityLocation location) {
        this.entityId = entityId;
        this.uuid = uuid;
        this.type = type;
        this.location = location;
    }

    public Vector3d position() {
        return location.position();
    }

    public void position(Vector3d position) {
        this.location = location.withPosition(position);
    }

    public float yaw() {
        return location.yaw();
    }

    public float pitch() {
        return location.pitch();
    }

    public void rotation(float yaw, float pitch) {
        this.location = location.withRotation(yaw, pitch);
    }
}
