package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.List;

public record ClientBoundUpdateEnabledFeaturesPacket(List<String> features) implements ClientBoundPacket {
    public ClientBoundUpdateEnabledFeaturesPacket {
        features = List.copyOf(features);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_ENABLED_FEATURES;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, features.size());
        for (String feature : features) {
            PacketCodec.writeIdentifier(out, feature);
        }
    }
}
