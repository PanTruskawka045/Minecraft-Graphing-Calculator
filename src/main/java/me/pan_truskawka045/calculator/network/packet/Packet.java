package me.pan_truskawka045.calculator.network.packet;

import io.netty.buffer.ByteBuf;

@FunctionalInterface
public interface Packet {
    void serialize(ByteBuf out);

    default void deserialize(ByteBuf in) {
        if (in.readableBytes() != 0) {
            throw new UnsupportedOperationException(getClass().getName() + " does not support deserialization");
        }
    }

    default void write(ByteBuf out) {
        serialize(out);
    }
}
