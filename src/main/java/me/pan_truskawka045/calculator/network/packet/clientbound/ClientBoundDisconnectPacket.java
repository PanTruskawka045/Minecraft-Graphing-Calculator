package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;

public record ClientBoundDisconnectPacket(int packetId, String message) implements ClientBoundPacket {
    @Override
    public void serialize(ByteBuf out) {
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        PacketCodec.writeString(out, "{\"text\":\"" + escaped + "\"}");
    }
}
