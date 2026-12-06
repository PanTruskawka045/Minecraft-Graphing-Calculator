package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundPlayerAbilitiesPacket(int flags, float flyingSpeed,
                                               float walkingSpeed) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_PLAYER_ABILITIES;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeByte(flags);
        out.writeFloat(flyingSpeed);
        out.writeFloat(walkingSpeed);
    }
}
