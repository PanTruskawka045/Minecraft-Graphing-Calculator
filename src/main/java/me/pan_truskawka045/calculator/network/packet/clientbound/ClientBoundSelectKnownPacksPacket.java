package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.KnownPack;
import me.pan_truskawka045.calculator.network.PacketCodec;
import me.pan_truskawka045.calculator.network.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.VarIntCodec;

import java.util.List;

public record ClientBoundSelectKnownPacksPacket(List<KnownPack> knownPacks) implements ClientBoundPacket {
    public ClientBoundSelectKnownPacksPacket {
        knownPacks = List.copyOf(knownPacks);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_SELECT_KNOWN_PACKS;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, knownPacks.size());
        for (KnownPack knownPack : knownPacks) {
            PacketCodec.writeKnownPack(out, knownPack);
        }
    }
}
