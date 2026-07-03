package me.pan_truskawka045.calculator.entity;

import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntityLocationTest {
    @Test
    void entityLocationCopiesMutableVectors() {
        Vector3d source = new Vector3d(1.0, 2.0, 3.0);
        TextDisplayEntity entity = new TextDisplayEntity(1, UUID.randomUUID(), source, "x", 0, new Matrix4d());

        source.set(9.0, 9.0, 9.0);
        Vector3d returned = entity.position();
        returned.set(8.0, 8.0, 8.0);

        assertEquals(new Vector3d(1.0, 2.0, 3.0), entity.position());
    }

    @Test
    void entityLocationUpdatesPositionAndRotationTogether() {
        TextDisplayEntity entity = new TextDisplayEntity(2, UUID.randomUUID(), new Vector3d(), "x", 0, new Matrix4d());

        entity.location(new EntityLocation(new Vector3d(4.0, 5.0, 6.0), 45.0f, 15.0f));

        assertEquals(new Vector3d(4.0, 5.0, 6.0), entity.position());
        assertEquals(45.0f, entity.yaw());
        assertEquals(15.0f, entity.pitch());
    }
}
