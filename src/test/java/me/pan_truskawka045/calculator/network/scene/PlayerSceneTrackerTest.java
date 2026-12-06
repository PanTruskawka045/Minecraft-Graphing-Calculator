package me.pan_truskawka045.calculator.network.scene;

import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerSceneTrackerTest {
    @Test
    void tracksSpawnedAndRemovedEntityIdsPerPlayer() {
        PlayerSceneTracker tracker = new PlayerSceneTracker();
        TextDisplayEntity first = entity(1);
        TextDisplayEntity second = entity(2);

        assertEquals(List.of(first, second), tracker.untracked(List.of(first, second)));

        tracker.markSpawned(List.of(first));

        assertEquals(List.of(second), tracker.untracked(List.of(first, second)));
        assertEquals(List.of(1), tracker.visibleRemoved(List.of(1, 3)));

        tracker.markRemoved(List.of(1));

        assertEquals(0, tracker.visibleCount());
        assertEquals(List.of(first, second), tracker.untracked(List.of(first, second)));
    }

    @Test
    void doesNotTrackOrSpawnEntityWithOwnPlayerId() {
        PlayerSceneTracker tracker = new PlayerSceneTracker(1);
        TextDisplayEntity ownId = entity(1);
        TextDisplayEntity sceneEntity = entity(2);

        assertEquals(List.of(sceneEntity), tracker.untracked(List.of(ownId, sceneEntity)));

        tracker.markSpawned(List.of(ownId, sceneEntity));

        assertEquals(1, tracker.visibleCount());
        assertEquals(List.of(2), tracker.visibleRemoved(List.of(1, 2)));
    }

    private static TextDisplayEntity entity(int id) {
        return new TextDisplayEntity(id, UUID.randomUUID(), new Vector3d(), "x", 0, new Matrix4d());
    }
}
