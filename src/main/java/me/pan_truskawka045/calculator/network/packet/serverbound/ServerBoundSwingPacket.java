package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ServerBoundSwingPacket(int hand, int animationAction) implements ServerBoundPacket {
    private static final int MAIN_HAND = 0;
    private static final int OFF_HAND = 1;
    private static final int SWING_MAIN_HAND_ACTION = 0;
    private static final int SWING_OFF_HAND_ACTION = 3;

    public static ServerBoundSwingPacket deserialize(ByteBuf in) {
        int hand = VarIntCodec.read(in);
        ServerBoundPacket.ensureFullyRead(in, "swing");
        return new ServerBoundSwingPacket(hand, animationAction(hand));
    }

    private static int animationAction(int hand) {
        return switch (hand) {
            case MAIN_HAND -> SWING_MAIN_HAND_ACTION;
            case OFF_HAND -> SWING_OFF_HAND_ACTION;
            default -> throw new IllegalArgumentException("Unknown swing hand " + hand);
        };
    }
}
