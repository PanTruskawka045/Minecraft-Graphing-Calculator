package me.pan_truskawka045.calculator.network.registry;

import me.pan_truskawka045.calculator.network.codec.NbtCodec;

public record RegistryDataEntry(String id, NbtCodec.Compound data) {
    public static RegistryDataEntry knownVanilla(String id) {
        return new RegistryDataEntry(id, null);
    }

    public static RegistryDataEntry withData(String id, NbtCodec.Compound data) {
        return new RegistryDataEntry(id, data);
    }

    public boolean hasData() {
        return data != null;
    }
}
