package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundSetHealthPacket(float health, int food, float saturation) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_HEALTH;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeFloat(health);
        VarIntCodec.write(out, food);
        out.writeFloat(saturation);
    }
}
