package me.pan_truskawka045.calculator.network.scene;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerChunkTrackerTest {
    @Test
    void tracksMissingChunksAroundPlayerPosition() {
        PlayerChunkTracker tracker = new PlayerChunkTracker(1);

        PlayerChunkTracker.ChunkUpdate initial = tracker.moveCenterToBlock(0.0, 18.0);

        assertEquals(new PlayerChunkTracker.ChunkPos(0, 1), initial.center());
        assertTrue(initial.centerChanged());
        assertEquals(9, initial.missingChunks().size());
        assertEquals(9, tracker.sentCount());

        PlayerChunkTracker.ChunkUpdate sameChunk = tracker.moveCenterToBlock(15.9, 31.9);

        assertEquals(new PlayerChunkTracker.ChunkPos(0, 1), sameChunk.center());
        assertFalse(sameChunk.centerChanged());
        assertTrue(sameChunk.missingChunks().isEmpty());

        PlayerChunkTracker.ChunkUpdate nextChunk = tracker.moveCenterToBlock(16.0, 31.0);

        assertEquals(new PlayerChunkTracker.ChunkPos(1, 1), nextChunk.center());
        assertTrue(nextChunk.centerChanged());
        assertEquals(List.of(
            new PlayerChunkTracker.ChunkPos(2, 0),
            new PlayerChunkTracker.ChunkPos(2, 1),
            new PlayerChunkTracker.ChunkPos(2, 2)
        ), nextChunk.missingChunks());
        assertEquals(12, tracker.sentCount());
    }

    @Test
    void usesFloorDivisionForNegativeCoordinates() {
        PlayerChunkTracker tracker = new PlayerChunkTracker(0);

        PlayerChunkTracker.ChunkUpdate update = tracker.moveCenterToBlock(-0.1, -16.0);

        assertEquals(new PlayerChunkTracker.ChunkPos(-1, -1), update.center());
        assertEquals(List.of(new PlayerChunkTracker.ChunkPos(-1, -1)), update.missingChunks());
    }
}
