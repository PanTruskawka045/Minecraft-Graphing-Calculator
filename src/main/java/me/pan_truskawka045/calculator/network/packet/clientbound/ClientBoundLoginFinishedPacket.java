package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundLoginFinishedPacket(LoginProfile profile) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Login.CLIENTBOUND_LOGIN_FINISHED;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeGameProfile(out, profile);
    }
}
