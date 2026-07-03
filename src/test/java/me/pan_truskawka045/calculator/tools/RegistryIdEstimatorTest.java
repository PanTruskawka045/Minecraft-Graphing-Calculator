package me.pan_truskawka045.calculator.tools;

import me.pan_truskawka045.calculator.network.BlockStateIds;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class RegistryIdEstimatorTest {
    @TempDir
    Path tempDir;

    @Test
    void estimatesDefaultBlockStateIdFromDeclarationsAndVariantCounts() throws Exception {
        Path blocks = tempDir.resolve("Blocks.java");
        Path states = tempDir.resolve("blockstates");
        Files.createDirectories(states);
        Files.writeString(blocks, """
            public static final Block AIR = register("air", props);
            public static final Block OAK_LOG = register("oak_log", props);
            public static final Block WHITE_CONCRETE = register("white_concrete", props);
            """);
        Files.writeString(states.resolve("air.json"), "{\"variants\":{\"\":{}}}");
        Files.writeString(states.resolve("oak_log.json"), "{\"variants\":{\"axis=x\":{},\"axis=y\":{},\"axis=z\":{}}}");
        Files.writeString(states.resolve("white_concrete.json"), "{\"variants\":{\"\":{}}}");

        RegistryIdEstimator.Estimate estimate = RegistryIdEstimator.estimateBlockStateId(blocks, states, "white_concrete");

        assertEquals(4, estimate.defaultBlockStateId());
        assertEquals(2, estimate.declarationsBefore());
    }

    @Test
    void localPaperSourceMatchesWhiteConcreteConstantWhenAvailable() throws Exception {
        Path root = Path.of("D:\\Spigot\\Paper 1.21.11");
        Path blocks = root.resolve("paper-server/.gradle/caches/paperweight/mache/base/sources/net/minecraft/world/level/block/Blocks.java");
        Path states = root.resolve("paper-server/.gradle/caches/paperweight/mache/base/resources/assets/minecraft/blockstates");
        assumeTrue(Files.exists(blocks) && Files.isDirectory(states), "Local Paper source is not available");

        RegistryIdEstimator.Estimate estimate = RegistryIdEstimator.estimateBlockStateId(blocks, states, "white_concrete");

        assertEquals(BlockStateIds.WHITE_CONCRETE, estimate.defaultBlockStateId());
    }
}
