package me.pan_truskawka045.calculator.network;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PlayerChunkTracker {
    private final int radius;
    private final Set<ChunkPos> sentChunks = new HashSet<>();
    private ChunkPos center;

    public PlayerChunkTracker(int radius) {
        if (radius < 0) {
            throw new IllegalArgumentException("radius must not be negative");
        }
        this.radius = radius;
    }

    public int radius() {
        return radius;
    }

    public ChunkUpdate moveCenterToBlock(double x, double z) {
        return moveCenterToChunk(chunkCoordinate(x), chunkCoordinate(z));
    }

    public ChunkUpdate moveCenterToChunk(int chunkX, int chunkZ) {
        ChunkPos nextCenter = new ChunkPos(chunkX, chunkZ);
        boolean centerChanged = !nextCenter.equals(center);
        center = nextCenter;

        List<ChunkPos> missing = new ArrayList<>();
        for (int x = chunkX - radius; x <= chunkX + radius; x++) {
            for (int z = chunkZ - radius; z <= chunkZ + radius; z++) {
                ChunkPos pos = new ChunkPos(x, z);
                if (sentChunks.add(pos)) {
                    missing.add(pos);
                }
            }
        }
        return new ChunkUpdate(nextCenter, centerChanged, List.copyOf(missing));
    }

    public int sentCount() {
        return sentChunks.size();
    }

    public void clear() {
        sentChunks.clear();
        center = null;
    }

    private static int chunkCoordinate(double blockCoordinate) {
        return Math.floorDiv((int) Math.floor(blockCoordinate), 16);
    }

    public record ChunkPos(int x, int z) {
    }

    public record ChunkUpdate(ChunkPos center, boolean centerChanged, List<ChunkPos> missingChunks) {
        public boolean isEmpty() {
            return !centerChanged && missingChunks.isEmpty();
        }
    }
}
