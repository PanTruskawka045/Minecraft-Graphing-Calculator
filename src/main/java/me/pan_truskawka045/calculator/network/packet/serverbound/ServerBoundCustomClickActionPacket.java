package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ServerBoundCustomClickActionPacket(String id, NbtCodec.Compound payload) implements ServerBoundPacket {
    public static ServerBoundCustomClickActionPacket deserialize(ByteBuf in) {
        String id = PacketCodec.readString(in, 32767);
        int length = VarIntCodec.read(in);
        ByteBuf nbtPayload = in.readSlice(length);
        NbtCodec.Compound compound = NbtCodec.readOptionalRootCompound(nbtPayload);
        ServerBoundPacket.ensureFullyRead(nbtPayload, "custom-click-action payload");
        ServerBoundPacket.ensureFullyRead(in, "custom-click-action");
        return new ServerBoundCustomClickActionPacket(id, compound);
    }
}
