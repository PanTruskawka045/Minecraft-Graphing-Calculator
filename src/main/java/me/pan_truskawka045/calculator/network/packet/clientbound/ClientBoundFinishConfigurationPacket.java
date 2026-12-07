package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public final class ClientBoundFinishConfigurationPacket extends AbstractClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION;
    }

    @Override
    public void serialize(ByteBuf out) {
    }
}
