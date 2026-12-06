package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.GraphDialogPayload;

public record ClientBoundShowGraphDialogPacket(int packetId, EquationDialog dialog) implements ClientBoundPacket {
    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, 0);
        NbtCodec.writeRootCompound(out, GraphDialogPayload.toTag(dialog));
    }
}
