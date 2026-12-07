package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundServerDataPacket(String motd, byte[] icon) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SERVER_DATA;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeLiteralComponent(out, motd);
        out.writeBoolean(icon != null);
        if (icon != null) {
            VarIntCodec.write(out, icon.length);
            out.writeBytes(icon);
        }
    }
}
