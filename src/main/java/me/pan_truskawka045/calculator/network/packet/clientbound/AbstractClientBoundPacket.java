package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public abstract class AbstractClientBoundPacket implements ClientBoundPacket {
    @Override
    public final ByteBuf toByteBuf() {
        ByteBuf out = Unpooled.buffer();
        VarIntCodec.write(out, packetId());
        serialize(out);
        return out;
    }
}
