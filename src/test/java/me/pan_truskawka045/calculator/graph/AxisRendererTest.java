package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityIdAllocator;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import org.joml.Matrix4d;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AxisRendererTest {
    @Test
    void axesAreUnitSegmentsCenteredOnCoordinates() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -1, 1, 2.0, 4, 16, 100);

        List<Entity> entities = new AxisRenderer().renderAxes(new EntityIdAllocator(), settings);

        List<BlockDisplayEntity> segments = entities.stream()
            .filter(BlockDisplayEntity.class::isInstance)
            .map(BlockDisplayEntity.class::cast)
            .filter(AxisRendererTest::isAxisSegment)
            .toList();
        assertEquals(9, segments.size());

        List<Matrix4d> xSegments = segments.stream()
            .filter(entity -> nearly(entity.transform().m00(), 2.0))
            .sorted(Comparator.comparingDouble(entity -> entity.position().x))
            .map(BlockDisplayEntity::transform)
            .toList();
        xSegments.forEach(transform -> {
            assertEquals(-1.0, transform.m30(), 1.0e-12);
            assertEquals(-0.02, transform.m31(), 1.0e-12);
            assertEquals(-0.02, transform.m32(), 1.0e-12);
        });
        List<Double> xCenters = segments.stream()
            .filter(entity -> nearly(entity.transform().m00(), 2.0))
            .sorted(Comparator.comparingDouble(entity -> entity.position().x))
            .map(entity -> rounded(entity.position().x))
            .toList();
        assertEquals(List.of(-2.0, 0.0, 2.0), xCenters);

        List<BlockDisplayEntity> ySegments = segments.stream()
            .filter(entity -> nearly(entity.transform().m11(), 2.0))
            .toList();
        assertEquals(List.of(2.0, 0.0, -2.0), ySegments.stream().map(entity -> rounded(entity.position().y)).toList());
        ySegments.forEach(entity -> assertEquals(-1.0, entity.transform().m31(), 1.0e-12));

        List<BlockDisplayEntity> ticks = entities.stream()
            .filter(BlockDisplayEntity.class::isInstance)
            .map(BlockDisplayEntity.class::cast)
            .filter(entity -> nearly(entity.transform().m00(), 0.08))
            .toList();
        ticks.forEach(entity -> {
            Matrix4d transform = entity.transform();
            assertEquals(-0.04, transform.m30(), 1.0e-12);
            assertEquals(-0.04, transform.m31(), 1.0e-12);
            assertEquals(-0.04, transform.m32(), 1.0e-12);
        });
    }

    @Test
    void axesUseDistinctConcreteColors() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -1, 1, 2.0, 4, 16, 100);

        List<BlockDisplayEntity> blocks = new AxisRenderer().renderAxes(new EntityIdAllocator(), settings).stream()
            .filter(BlockDisplayEntity.class::isInstance)
            .map(BlockDisplayEntity.class::cast)
            .toList();

        blocks.stream()
            .filter(entity -> nearly(entity.transform().m00(), 2.0) || nearly(entity.position().x, -2.0))
            .filter(entity -> nearly(entity.position().y, 0.0))
            .filter(entity -> nearly(entity.position().z, 0.0))
            .forEach(entity -> assertEquals("minecraft:red_concrete", entity.blockState()));
        blocks.stream()
            .filter(entity -> nearly(entity.transform().m11(), 2.0) || nearly(entity.position().y, -2.0))
            .filter(entity -> nearly(entity.position().x, 0.0))
            .filter(entity -> nearly(entity.position().z, 0.0))
            .forEach(entity -> assertEquals("minecraft:lime_concrete", entity.blockState()));
        blocks.stream()
            .filter(entity -> nearly(entity.transform().m22(), 2.0) || nearly(entity.position().z, -2.0))
            .filter(entity -> nearly(entity.position().x, 0.0))
            .filter(entity -> nearly(entity.position().y, 0.0))
            .forEach(entity -> assertEquals("minecraft:blue_concrete", entity.blockState()));
    }

    @Test
    void originTickIsWhite() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -1, 1, 2.0, 4, 16, 100);

        List<BlockDisplayEntity> originTicks = new AxisRenderer().renderAxes(new EntityIdAllocator(), settings).stream()
            .filter(BlockDisplayEntity.class::isInstance)
            .map(BlockDisplayEntity.class::cast)
            .filter(entity -> nearly(entity.transform().m00(), 0.08))
            .filter(entity -> nearly(entity.position().x, 0.0))
            .filter(entity -> nearly(entity.position().y, 0.0))
            .filter(entity -> nearly(entity.position().z, 0.0))
            .toList();

        assertEquals(1, originTicks.size());
        assertEquals("minecraft:white_concrete", originTicks.getFirst().blockState());
    }

    @Test
    void axisLabelsAreLargerOffsetFromAxesAndBillboarded() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -1, 1, 2.0, 4, 16, 100);

        List<TextDisplayEntity> labels = new AxisRenderer().renderAxes(new EntityIdAllocator(), settings).stream()
            .filter(TextDisplayEntity.class::isInstance)
            .map(TextDisplayEntity.class::cast)
            .toList();

        assertEquals(10, labels.size());
        assertLabel(labels, "X", 3.0, 0.9, 0.0);
        assertLabel(labels, "Y", 0.9, 3.0, 0.0);
        assertLabel(labels, "Z", 0.0, 0.9, 3.0);
        assertLabel(labels, "0", 0.9, 0.9, 0.0);
        assertLabel(labels, "-1", -2.0, 0.9, 0.0);
        assertLabel(labels, "1", 2.0, 0.9, 0.0);
        assertLabel(labels, "-1", 0.0, 0.9, -2.0);
        assertLabel(labels, "1", 0.0, 0.9, 2.0);
        assertLabel(labels, "-1", 0.9, -2.0, 0.0);
        assertLabel(labels, "1", 0.9, 2.0, 0.0);
        labels.forEach(label -> {
            assertEquals(TextDisplayEntity.BILLBOARD_CENTER, label.billboard());
            assertEquals(0.7, label.transform().m00(), 1.0e-12);
            assertEquals(0.7, label.transform().m11(), 1.0e-12);
        });
    }

    private static boolean isAxisSegment(BlockDisplayEntity entity) {
        Matrix4d transform = entity.transform();
        return nearly(transform.m00(), 2.0) || nearly(transform.m11(), 2.0) || nearly(transform.m22(), 2.0);
    }

    private static void assertLabel(List<TextDisplayEntity> labels, String text, double x, double y, double z) {
        labels.stream()
            .filter(candidate -> candidate.text().equals(text))
            .filter(candidate -> nearly(candidate.position().x, x))
            .filter(candidate -> nearly(candidate.position().y, y))
            .filter(candidate -> nearly(candidate.position().z, z))
            .findFirst()
            .orElseThrow();
    }

    private static double rounded(double value) {
        return Math.rint(value * 100.0) / 100.0;
    }

    private static boolean nearly(double actual, double expected) {
        return Math.abs(actual - expected) < 1.0e-12;
    }
}
