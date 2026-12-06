package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.registry.MinimalRegistryTags;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.List;

public record ClientBoundUpdateTagsPacket(
        List<MinimalRegistryTags.TagRegistry> registries) implements ClientBoundPacket {
    public ClientBoundUpdateTagsPacket {
        registries = List.copyOf(registries);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_TAGS;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, registries.size());
        for (MinimalRegistryTags.TagRegistry registry : registries) {
            PacketCodec.writeResourceKey(out, registry.registry());
            VarIntCodec.write(out, registry.tags().size());
            for (MinimalRegistryTags.TagPayload tag : registry.tags()) {
                PacketCodec.writeIdentifier(out, tag.id());
                VarIntCodec.write(out, tag.entryIds().length);
                for (int entryId : tag.entryIds()) {
                    VarIntCodec.write(out, entryId);
                }
            }
        }
    }
}
