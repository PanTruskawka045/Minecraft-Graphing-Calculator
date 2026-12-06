package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.network.registry.MinimalRegistryTags;
import me.pan_truskawka045.calculator.network.registry.RegistryDataEntry;

import java.util.List;

public final class ClientboundCommonPackets {
    private ClientboundCommonPackets() {
    }

    public static ByteBuf configurationKeepAlive(long id) {
        return new ClientBoundConfigurationKeepAlivePacket(id).toByteBuf();
    }

    public static ByteBuf playKeepAlive(long id) {
        return new ClientBoundPlayKeepAlivePacket(id).toByteBuf();
    }

    public static ByteBuf selectKnownPacks(List<KnownPack> knownPacks) {
        return new ClientBoundSelectKnownPacksPacket(knownPacks).toByteBuf();
    }

    public static ByteBuf registryData(String registry, List<RegistryDataEntry> entries) {
        return new ClientBoundRegistryDataPacket(registry, entries).toByteBuf();
    }

    public static ByteBuf updateEnabledFeatures() {
        return new ClientBoundUpdateEnabledFeaturesPacket().toByteBuf();
    }

    public static ByteBuf updateTags() {
        return new ClientBoundUpdateTagsPacket(MinimalRegistryTags.registries()).toByteBuf();
    }

    public static ByteBuf showGraphDialog(EquationDialog dialog) {
        return new ClientBoundShowGraphDialogPacket(ProtocolRegistry.Configuration.CLIENTBOUND_SHOW_DIALOG, dialog).toByteBuf();
    }

    public static ByteBuf showGraphDialogPlay(EquationDialog dialog) {
        return new ClientBoundShowGraphDialogPacket(ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG, dialog).toByteBuf();
    }

    public static ByteBuf clearDialog() {
        return new ClientBoundClearDialogPacket(ProtocolRegistry.Configuration.CLIENTBOUND_CLEAR_DIALOG).toByteBuf();
    }

    public static ByteBuf clearDialogPlay() {
        return new ClientBoundClearDialogPacket(ProtocolRegistry.Play.CLIENTBOUND_CLEAR_DIALOG).toByteBuf();
    }
}
