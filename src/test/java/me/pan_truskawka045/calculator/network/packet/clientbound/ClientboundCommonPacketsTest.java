package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.dialog.GraphDialogPayload;
import me.pan_truskawka045.calculator.graph.GraphColor;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.network.registry.MinimalRegistryTags;
import me.pan_truskawka045.calculator.network.registry.RegistryDataEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientboundCommonPacketsTest {
    @Test
    void configurationKeepAliveSerializesPacketIdAndLongPayload() {
        ByteBuf packet = new ClientBoundConfigurationKeepAlivePacket(123456789L).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_KEEP_ALIVE, VarIntCodec.read(packet));
        assertEquals(123456789L, packet.readLong());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void playKeepAliveSerializesPacketIdAndLongPayload() {
        ByteBuf packet = new ClientBoundPlayKeepAlivePacket(987654321L).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE, VarIntCodec.read(packet));
        assertEquals(987654321L, packet.readLong());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void selectKnownPacksSerializesVanillaCorePack() {
        ByteBuf packet = new ClientBoundSelectKnownPacksPacket(List.of(KnownPack.vanillaCore("1.21.11"))).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_SELECT_KNOWN_PACKS, VarIntCodec.read(packet));
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals(new KnownPack("minecraft", "core", "1.21.11"), PacketCodec.readKnownPack(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void registryDataSerializesKnownVanillaEntriesWithEmptyData() {
        ByteBuf packet = new ClientBoundRegistryDataPacket("minecraft:chat_type",
            List.of(RegistryDataEntry.knownVanilla("minecraft:chat"), RegistryDataEntry.knownVanilla("minecraft:raw"))).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA, VarIntCodec.read(packet));
        assertEquals("minecraft:chat_type", PacketCodec.readString(packet, 32767));
        assertEquals(2, VarIntCodec.read(packet));
        assertEquals("minecraft:chat", PacketCodec.readString(packet, 32767));
        assertEquals(false, packet.readBoolean());
        assertEquals("minecraft:raw", PacketCodec.readString(packet, 32767));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void registryDataSerializesEntriesWithNbtData() {
        ByteBuf packet = new ClientBoundRegistryDataPacket("minecraft:dimension_type",
            List.of(RegistryDataEntry.withData("minecraft:overworld", NbtCodec.compound(java.util.Map.of(
                "height", NbtCodec.intValue(384),
                "min_y", NbtCodec.intValue(-64)
            ))))).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA, VarIntCodec.read(packet));
        assertEquals("minecraft:dimension_type", PacketCodec.readString(packet, 32767));
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals("minecraft:overworld", PacketCodec.readString(packet, 32767));
        assertEquals(true, packet.readBoolean());
        NbtCodec.Compound data = NbtCodec.readOptionalRootCompound(packet);
        assertEquals(384, NbtCodec.intLikeValue(data, "height"));
        assertEquals(-64, NbtCodec.intLikeValue(data, "min_y"));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void updateEnabledFeaturesSerializesVanillaFeatureSet() {
        ByteBuf packet = new ClientBoundUpdateEnabledFeaturesPacket(List.of("minecraft:vanilla")).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_ENABLED_FEATURES, VarIntCodec.read(packet));
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals("minecraft:vanilla", PacketCodec.readString(packet, 32767));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void updateTagsSerializesRegistryTagPayloadsNeededForKnownVanillaData() {
        ByteBuf packet = new ClientBoundUpdateTagsPacket(MinimalRegistryTags.registries()).toByteBuf();

        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_TAGS, VarIntCodec.read(packet));
        assertEquals(6, VarIntCodec.read(packet));

        assertEquals("minecraft:enchantment", PacketCodec.readString(packet, 32767));
        assertEquals(22, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:curse", 2, 41);
        assertTag(packet, "minecraft:double_trade_price", 2, 41, 38, 36, 14, 23, 42);
        assertTag(packet, "minecraft:exclusive_set/armor", 28, 3, 11, 27);
        skipTags(packet, 19);

        assertEquals("minecraft:dialog", PacketCodec.readString(packet, 32767));
        assertEquals(2, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:pause_screen_additions");
        assertTag(packet, "minecraft:quick_actions");

        assertEquals("minecraft:timeline", PacketCodec.readString(packet, 32767));
        assertEquals(4, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:in_end", 3);
        assertTag(packet, "minecraft:in_nether", 3);
        assertTag(packet, "minecraft:in_overworld", 3, 0, 2, 1);
        assertTag(packet, "minecraft:universal", 3);

        assertEquals("minecraft:item", PacketCodec.readString(packet, 32767));
        assertEquals(33, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:foot_armor", 941, 945, 949, 961, 953, 957, 965);
        assertTag(packet, "minecraft:enchantable/foot_armor", 941, 945, 949, 961, 953, 957, 965);
        skipTags(packet, 8);
        assertTag(packet, "minecraft:arrows", 879, 1277, 1276);
        skipTags(packet, 22);

        assertEquals("minecraft:block", PacketCodec.readString(packet, 32767));
        assertEquals(3, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:blocks_wind_charge_explosions", 506, 34);
        assertTag(packet, "minecraft:lightning_rods", 1071, 1072, 1073, 1074, 1075, 1076, 1077, 1078);
        assertTag(packet, "minecraft:soul_speed_blocks", 285, 286);

        assertEquals("minecraft:entity_type", PacketCodec.readString(packet, 32767));
        assertEquals(9, VarIntCodec.read(packet));
        assertTag(packet, "minecraft:arrows", 6, 123);
        assertTag(packet, "minecraft:arthropod", 11, 42, 114, 124, 22);
        skipTags(packet, 6);
        assertTag(packet, "minecraft:sensitive_to_smite", 115, 128, 146, 116, 16, 97, 151, 20, 150, 153, 154, 149, 38, 67, 152, 145, 99);
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void nbtIntLikeValueReturnsNullForMissingKey() {
        assertEquals(null, NbtCodec.intLikeValue(NbtCodec.compound(java.util.Map.of()), "precision"));
    }

    @Test
    void showGraphDialogPlaySerializesDirectDialogHolderAsNbtCompound() {
        ByteBuf packet = new ClientBoundShowDialogPacket(ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG,
                GraphDialogPayload.toTag(EquationDialog.graph("sin(x)", 32, 96, GraphColor.RED))).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG, VarIntCodec.read(packet));
        assertEquals(0, VarIntCodec.read(packet));
        NbtCodec.Compound dialog = NbtCodec.readOptionalRootCompound(packet);
        assertEquals("minecraft:multi_action", NbtCodec.stringValue(dialog, "type"));
        assertEquals(0, packet.readableBytes());
    }

    private static void assertTag(ByteBuf packet, String id, int... entryIds) {
        assertEquals(id, PacketCodec.readString(packet, 32767));
        assertEquals(entryIds.length, VarIntCodec.read(packet));
        for (int entryId : entryIds) {
            assertEquals(entryId, VarIntCodec.read(packet));
        }
    }

    private static void skipTags(ByteBuf packet, int count) {
        for (int i = 0; i < count; i++) {
            PacketCodec.readString(packet, 32767);
            int entryCount = VarIntCodec.read(packet);
            for (int j = 0; j < entryCount; j++) {
                VarIntCodec.read(packet);
            }
        }
    }
}
