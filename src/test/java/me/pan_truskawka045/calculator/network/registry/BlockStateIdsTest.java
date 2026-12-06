package me.pan_truskawka045.calculator.network.registry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlockStateIdsTest {
    @Test
    void knownBlockStatesResolve() {
        assertEquals(0, BlockStateIds.idFor("minecraft:air"));
        assertEquals(14828, BlockStateIds.WHITE_CONCRETE);
        assertEquals(14833, BlockStateIds.LIME_CONCRETE);
        assertEquals(14839, BlockStateIds.BLUE_CONCRETE);
        assertEquals(14842, BlockStateIds.RED_CONCRETE);
        assertEquals(BlockStateIds.WHITE_CONCRETE, BlockStateIds.idFor("minecraft:white_concrete"));
        assertEquals(BlockStateIds.LIME_CONCRETE, BlockStateIds.idFor("minecraft:lime_concrete"));
        assertEquals(BlockStateIds.BLUE_CONCRETE, BlockStateIds.idFor("minecraft:blue_concrete"));
        assertEquals(BlockStateIds.RED_CONCRETE, BlockStateIds.idFor("minecraft:red_concrete"));
        assertEquals(BlockStateIds.WHITE_CONCRETE, BlockStateIds.idFor("minecraft:white_concrete[]"));
    }

    @Test
    void unknownBlockStateFailsLoudly() {
        assertThrows(IllegalArgumentException.class, () -> BlockStateIds.idFor("minecraft:stone"));
    }
}
