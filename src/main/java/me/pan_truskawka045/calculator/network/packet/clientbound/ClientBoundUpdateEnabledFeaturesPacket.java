package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public final class ClientBoundUpdateEnabledFeaturesPacket extends AbstractClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_ENABLED_FEATURES;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, 1);
        PacketCodec.writeIdentifier(out, "minecraft:vanilla");
    }
}
