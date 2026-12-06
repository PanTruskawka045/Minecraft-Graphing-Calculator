package me.pan_truskawka045.calculator.network.scene;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.util.List;

public final class SceneSender {
    private final ScenePacketBatcher batcher;

    public SceneSender(int maxPacketsPerBatch) {
        this.batcher = new ScenePacketBatcher(maxPacketsPerBatch);
    }

    public int send(ChannelHandlerContext ctx, List<ByteBuf> packets) {
        int sent = 0;
        for (List<ByteBuf> batch : batcher.batches(packets)) {
            for (ByteBuf packet : batch) {
                ctx.write(packet);
                sent++;
            }
            ctx.flush();
        }
        return sent;
    }
}
