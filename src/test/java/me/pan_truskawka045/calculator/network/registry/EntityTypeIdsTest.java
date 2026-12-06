package me.pan_truskawka045.calculator.network.registry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityTypeIdsTest {
    @Test
    void displayEntityIdsMatchLocalPaper12111RegistryOrder() {
        assertEquals(15, EntityTypeIds.idFor("minecraft:block_display"));
        assertEquals(155, EntityTypeIds.idFor("minecraft:player"));
        assertEquals(131, EntityTypeIds.idFor("minecraft:text_display"));
    }

    @Test
    void unsupportedEntityTypeFailsLoudly() {
        assertThrows(IllegalArgumentException.class, () -> EntityTypeIds.idFor("minecraft:pig"));
    }
}
