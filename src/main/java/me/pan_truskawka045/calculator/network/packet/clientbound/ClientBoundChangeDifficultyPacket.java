package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundChangeDifficultyPacket(int difficulty, boolean locked) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_CHANGE_DIFFICULTY;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeByte(difficulty);
        out.writeBoolean(locked);
    }
}
