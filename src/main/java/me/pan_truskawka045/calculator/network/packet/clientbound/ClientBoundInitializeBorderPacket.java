package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundInitializeBorderPacket(
        double centerX,
        double centerZ,
        double oldSize,
        double newSize,
        long lerpTime,
        int absoluteMaxSize,
        int warningBlocks,
        int warningTime
) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_INITIALIZE_BORDER;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeDouble(centerX);
        out.writeDouble(centerZ);
        out.writeDouble(oldSize);
        out.writeDouble(newSize);
        VarIntCodec.writeLong(out, lerpTime);
        VarIntCodec.write(out, absoluteMaxSize);
        VarIntCodec.write(out, warningBlocks);
        VarIntCodec.write(out, warningTime);
    }
}
