package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

public record ClientBoundEmptyPlayerInventoryMenuPacket(int containerId, int stateId, int slots) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_CONTAINER_SET_CONTENT;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, containerId);
        VarIntCodec.write(out, stateId);
        VarIntCodec.write(out, slots);
        for (int i = 0; i < slots; i++) {
            PacketPayloads.writeEmptyItemStack(out);
        }
        PacketPayloads.writeEmptyItemStack(out);
    }
}
