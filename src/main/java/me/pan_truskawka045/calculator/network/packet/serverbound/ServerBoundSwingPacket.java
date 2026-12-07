package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ServerBoundSwingPacket(int hand) implements ServerBoundPacket {
    private static final int MAIN_HAND = 0;
    private static final int OFF_HAND = 1;

    public static ServerBoundSwingPacket deserialize(ByteBuf in) {
        int hand = VarIntCodec.read(in);
        ServerBoundPacket.ensureFullyRead(in, "swing");
        if (hand != MAIN_HAND && hand != OFF_HAND) {
            throw new IllegalArgumentException("Unknown swing hand " + hand);
        }
        return new ServerBoundSwingPacket(hand);
    }
}
