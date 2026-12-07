package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundShowDialogPacket(int packetId, NbtCodec.Compound dialog) implements ClientBoundPacket {
    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, 0);
        NbtCodec.writeRootCompound(out, dialog);
    }
}
