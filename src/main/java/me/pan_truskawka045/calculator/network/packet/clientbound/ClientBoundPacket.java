package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.Packet;
import me.pan_truskawka045.calculator.network.VarIntCodec;

public interface ClientBoundPacket extends Packet {
    int packetId();

    default ByteBuf toByteBuf() {
        ByteBuf out = Unpooled.buffer();
        VarIntCodec.write(out, packetId());
        serialize(out);
        return out;
    }
}
