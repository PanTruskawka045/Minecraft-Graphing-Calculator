package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerBoundCustomClickActionPacketTest {
    @Test
    void deserializesDialogColorPayload() {
        ByteBuf packet = Unpooled.buffer();
        PacketCodec.writeString(packet, "minecraft:graph_submit");
        ByteBuf payload = Unpooled.buffer();
        NbtCodec.writeRootCompound(payload, NbtCodec.compound(Map.of(
            "equation", NbtCodec.string("x + z"),
            "precision", NbtCodec.floatValue(12.0f),
            "color", NbtCodec.string("sky")
        )));
        VarIntCodec.write(packet, payload.readableBytes());
        packet.writeBytes(payload);

        ServerBoundCustomClickActionPacket decoded = ServerBoundCustomClickActionPacket.deserialize(packet);

        assertEquals("graph_submit", decoded.payload().get("action"));
        assertEquals("x + z", decoded.payload().get("equation"));
        assertEquals("12", decoded.payload().get("precision"));
        assertEquals("sky", decoded.payload().get("color"));
    }
}
