package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.LinkedHashMap;
import java.util.Map;

public record ServerBoundCustomClickActionPacket(String id, Map<String, String> payload) implements ServerBoundPacket {
    public ServerBoundCustomClickActionPacket {
        payload = Map.copyOf(payload);
    }

    public static ServerBoundCustomClickActionPacket deserialize(ByteBuf in) {
        String id = PacketCodec.readString(in, 32767);
        int length = VarIntCodec.read(in);
        ByteBuf nbtPayload = in.readSlice(length);
        NbtCodec.Compound compound = NbtCodec.readOptionalRootCompound(nbtPayload);
        ServerBoundPacket.ensureFullyRead(in, "custom-click-action");

        Map<String, String> payload = new LinkedHashMap<>();
        String action = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        payload.put("action", action);
        String equation = NbtCodec.stringValue(compound, "equation");
        if (equation != null) {
            payload.put("equation", equation);
        }
        Integer precision = NbtCodec.intLikeValue(compound, "precision");
        if (precision != null) {
            payload.put("precision", Integer.toString(precision));
        }
        String color = NbtCodec.stringValue(compound, "color");
        if (color != null) {
            payload.put("color", color);
        }
        return new ServerBoundCustomClickActionPacket(id, payload);
    }
}
