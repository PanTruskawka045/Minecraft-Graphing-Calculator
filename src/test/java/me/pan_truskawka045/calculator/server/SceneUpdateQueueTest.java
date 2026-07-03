package me.pan_truskawka045.calculator.server;

import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityLocation;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SceneUpdateQueueTest {
    @Test
    void drainsQueuedRemoveAndTrackedAdditions() {
        SceneUpdateQueue queue = new SceneUpdateQueue();
        Entity first = entity(1);
        Entity second = entity(2);

        queue.queue(List.of(9), List.of(2), List.of(first, second));

        SceneUpdate update = queue.drain();
        assertEquals(List.of(9), update.removedEntityIds());
        assertEquals(List.of(second), update.addedEntities());
        assertTrue(queue.drain().isEmpty());
    }

    private static Entity entity(int id) {
        return new TestEntity(id);
    }

    private static final class TestEntity extends Entity {
        private TestEntity(int id) {
            super(id, UUID.randomUUID(), "minecraft:test", EntityLocation.at(new Vector3d()));
        }
    }
}
