package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

public record ClientBoundPlayerInfoUpdatePacket(LoginProfile profile) implements ClientBoundPacket {
    private static final int PLAYER_INFO_ACTIONS = 8;
    private static final int PLAYER_INFO_INITIALIZE_ACTIONS = 0xFF;
    private static final int GAME_MODE_CREATIVE = 1;

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketPayloads.writeFixedBitSet(out, PLAYER_INFO_INITIALIZE_ACTIONS, PLAYER_INFO_ACTIONS);
        VarIntCodec.write(out, 1);
        PacketCodec.writeUuid(out, profile.uuid());
        PacketCodec.writeString(out, profile.name());
        VarIntCodec.write(out, 0);
        out.writeBoolean(false);
        VarIntCodec.write(out, GAME_MODE_CREATIVE);
        out.writeBoolean(true);
        VarIntCodec.write(out, 0);
        out.writeBoolean(false);
        VarIntCodec.write(out, 0);
        out.writeBoolean(true);
    }
}
