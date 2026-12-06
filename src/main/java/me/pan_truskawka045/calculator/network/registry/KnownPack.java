package me.pan_truskawka045.calculator.network.registry;

public record KnownPack(String namespace, String id, String version) {
    public static KnownPack vanillaCore(String version) {
        return new KnownPack("minecraft", "core", version);
    }
}
