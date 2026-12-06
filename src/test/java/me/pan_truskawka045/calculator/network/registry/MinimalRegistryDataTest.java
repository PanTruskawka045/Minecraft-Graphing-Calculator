package me.pan_truskawka045.calculator.network.registry;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinimalRegistryDataTest {
    @Test
    void dimensionTypeKeepsOverworldAtIdZeroForLoginSpawnInfo() {
        MinimalRegistryData.RegistryPacket dimensionType = packetByRegistry().get("minecraft:dimension_type");

        assertEquals("minecraft:dimension_type", dimensionType.registry());
        assertEquals("minecraft:overworld", dimensionType.entries().getFirst().id());
        assertEquals(true, dimensionType.entries().getFirst().hasData());
    }

    @Test
    void catalogMatchesPaper12111SynchronizedRegistryOrder() {
        assertEquals(List.of(
            "minecraft:worldgen/biome",
            "minecraft:chat_type",
            "minecraft:trim_pattern",
            "minecraft:trim_material",
            "minecraft:wolf_variant",
            "minecraft:wolf_sound_variant",
            "minecraft:pig_variant",
            "minecraft:frog_variant",
            "minecraft:cat_variant",
            "minecraft:cow_variant",
            "minecraft:chicken_variant",
            "minecraft:zombie_nautilus_variant",
            "minecraft:painting_variant",
            "minecraft:dimension_type",
            "minecraft:damage_type",
            "minecraft:banner_pattern",
            "minecraft:enchantment",
            "minecraft:jukebox_song",
            "minecraft:instrument",
            "minecraft:test_environment",
            "minecraft:test_instance",
            "minecraft:dialog",
            "minecraft:timeline"
        ), MinimalRegistryData.packets().stream().map(MinimalRegistryData.RegistryPacket::registry).toList());
    }

    @Test
    void catalogContainsEntriesUsedByPlayBootstrap() {
        Map<String, MinimalRegistryData.RegistryPacket> packets = packetByRegistry();

        assertEquals(57, indexOf(packets.get("minecraft:worldgen/biome"), "minecraft:the_void"));
        assertEquals(0, indexOf(packets.get("minecraft:dimension_type"), "minecraft:overworld"));
        assertEquals(18, indexOf(packets.get("minecraft:damage_type"), "minecraft:generic"));
    }

    @Test
    void overworldDimensionTypeCarriesRequiredNetworkData() {
        RegistryDataEntry overworld = packetByRegistry().get("minecraft:dimension_type").entries().getFirst();

        assertEquals(true, overworld.hasData());
        assertEquals(384, NbtCodec.intLikeValue(overworld.data(), "height"));
        assertEquals(-64, NbtCodec.intLikeValue(overworld.data(), "min_y"));
        assertEquals(384, NbtCodec.intLikeValue(overworld.data(), "logical_height"));
        assertEquals("#minecraft:infiniburn_overworld", NbtCodec.stringValue(overworld.data(), "infiniburn"));
    }

    @Test
    void encodedPacketsMatchCatalogOrder() {
        List<ByteBuf> packets = MinimalRegistryData.encodedPackets();

        assertEquals(MinimalRegistryData.packets().size(), packets.size());
        for (int i = 0; i < packets.size(); i++) {
            ByteBuf packet = packets.get(i);
            assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA, VarIntCodec.read(packet));
            assertEquals(MinimalRegistryData.packets().get(i).registry(), PacketCodec.readString(packet, 32767));
        }
    }

    private static Map<String, MinimalRegistryData.RegistryPacket> packetByRegistry() {
        return MinimalRegistryData.packets().stream()
            .collect(Collectors.toMap(MinimalRegistryData.RegistryPacket::registry, packet -> packet));
    }

    private static int indexOf(MinimalRegistryData.RegistryPacket packet, String id) {
        for (int i = 0; i < packet.entries().size(); i++) {
            if (packet.entries().get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
