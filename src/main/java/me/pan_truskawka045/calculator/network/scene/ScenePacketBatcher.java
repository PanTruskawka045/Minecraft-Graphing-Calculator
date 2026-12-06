package me.pan_truskawka045.calculator.network.scene;

import io.netty.buffer.ByteBuf;

import java.util.ArrayList;
import java.util.List;

public final class ScenePacketBatcher {
    private final int maxPacketsPerBatch;

    public ScenePacketBatcher(int maxPacketsPerBatch) {
        if (maxPacketsPerBatch < 1) {
            throw new IllegalArgumentException("maxPacketsPerBatch must be positive");
        }
        this.maxPacketsPerBatch = maxPacketsPerBatch;
    }

    public List<List<ByteBuf>> batches(List<ByteBuf> packets) {
        List<List<ByteBuf>> result = new ArrayList<>();
        for (int start = 0; start < packets.size(); start += maxPacketsPerBatch) {
            int end = Math.min(start + maxPacketsPerBatch, packets.size());
            result.add(List.copyOf(packets.subList(start, end)));
        }
        return List.copyOf(result);
    }
}
