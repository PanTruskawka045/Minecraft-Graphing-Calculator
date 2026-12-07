package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.packet.Packet;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public interface ClientBoundPacket extends Packet {
    int packetId();

    default ByteBuf toByteBuf() {
        ByteBuf out = Unpooled.buffer();
        try {
            VarIntCodec.write(out, packetId());
            serialize(out);
            return out;
        } catch (RuntimeException | Error e) {
            out.release();
            throw e;
        }
    }
}
