package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.ArrayList;
import java.util.List;

public record ServerBoundSelectKnownPacksPacket(List<KnownPack> knownPacks) implements ServerBoundPacket {
    public ServerBoundSelectKnownPacksPacket {
        knownPacks = List.copyOf(knownPacks);
    }

    public static ServerBoundSelectKnownPacksPacket deserialize(ByteBuf in) {
        int count = VarIntCodec.read(in);
        if (count < 0 || count > 64) {
            throw new IllegalArgumentException("Known pack count out of range: " + count);
        }
        List<KnownPack> knownPacks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            knownPacks.add(PacketCodec.readKnownPack(in));
        }
        ServerBoundPacket.ensureFullyRead(in, "select-known-packs");
        return new ServerBoundSelectKnownPacksPacket(knownPacks);
    }
}
