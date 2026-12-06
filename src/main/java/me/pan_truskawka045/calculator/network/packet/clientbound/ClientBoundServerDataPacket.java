package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundServerDataPacket(String motd) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SERVER_DATA;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeLiteralComponent(out, motd);
        out.writeBoolean(false);
    }
}
