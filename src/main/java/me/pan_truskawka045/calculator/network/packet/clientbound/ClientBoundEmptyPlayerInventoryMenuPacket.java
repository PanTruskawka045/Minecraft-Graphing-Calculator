package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

public final class ClientBoundEmptyPlayerInventoryMenuPacket extends AbstractClientBoundPacket {
    private static final int PLAYER_INVENTORY_MENU_SLOTS = 46;

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_CONTAINER_SET_CONTENT;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, 0);
        VarIntCodec.write(out, 0);
        VarIntCodec.write(out, PLAYER_INVENTORY_MENU_SLOTS);
        for (int i = 0; i < PLAYER_INVENTORY_MENU_SLOTS; i++) {
            PacketPayloads.writeEmptyItemStack(out);
        }
        PacketPayloads.writeEmptyItemStack(out);
    }
}
