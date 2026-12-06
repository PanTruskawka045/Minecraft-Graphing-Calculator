package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.registry.RegistryDataEntry;

import java.util.List;

public record ClientBoundRegistryDataPacket(String registry,
                                            List<RegistryDataEntry> entries) implements ClientBoundPacket {
    public ClientBoundRegistryDataPacket {
        entries = List.copyOf(entries);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeResourceKey(out, registry);
        VarIntCodec.write(out, entries.size());
        for (RegistryDataEntry entry : entries) {
            PacketCodec.writeIdentifier(out, entry.id());
            out.writeBoolean(entry.hasData());
            if (entry.hasData()) {
                NbtCodec.writeRootCompound(out, entry.data());
            }
        }
    }
}
