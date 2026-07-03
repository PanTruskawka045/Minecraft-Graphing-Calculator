package me.pan_truskawka045.calculator.entity;

import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityTrackerTest {
    @Test
    void allocatedIdsUseSingleMonotonicCounter() {
        int first = EntityTracker.nextEntityId();
        int second = EntityTracker.nextEntityId();

        assertNotEquals(first, second);
    }

    @Test
    void rejectsLocallyDuplicatedEntityIds() {
        int entityId = EntityTracker.nextEntityId();
        EntityTracker tracker = new EntityTracker();

        tracker.add(entity(entityId));

        assertThrows(IllegalArgumentException.class, () -> tracker.add(entity(entityId)));
    }

    @Test
    void allowsSameExternalIdInDifferentTrackers() {
        int entityId = EntityTracker.nextEntityId();
        EntityTracker firstTracker = new EntityTracker();
        EntityTracker secondTracker = new EntityTracker();

        firstTracker.add(entity(entityId));
        secondTracker.add(entity(entityId));
    }

    private static TextDisplayEntity entity(int id) {
        return new TextDisplayEntity(id, UUID.randomUUID(), new Vector3d(), "x", 0, new Matrix4d());
    }
}
