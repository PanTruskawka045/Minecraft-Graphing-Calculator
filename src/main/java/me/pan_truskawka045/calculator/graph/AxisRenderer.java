package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityIdAllocator;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import org.joml.Matrix4d;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AxisRenderer {
    private static final String X_AXIS_BLOCK = "minecraft:red_concrete";
    private static final String Y_AXIS_BLOCK = "minecraft:lime_concrete";
    private static final String Z_AXIS_BLOCK = "minecraft:blue_concrete";
    private static final String ORIGIN_BLOCK = "minecraft:white_concrete";
    private static final double AXIS_THICKNESS = 0.04;
    private static final double TICK_SIZE = 0.08;
    private static final double LABEL_SCALE = 0.7;
    private static final double LABEL_OFFSET_SCALE = 0.45;

    public List<Entity> renderAxes(EntityIdAllocator ids, GraphSettings settings) {
        List<Entity> entities = new ArrayList<>();
        double scale = settings.scale();
        double labelOffset = Math.max(LABEL_OFFSET_SCALE * scale, TICK_SIZE * 4.0);

        int xMin = (int) Math.ceil(settings.xMin());
        int xMax = (int) Math.floor(settings.xMax());
        for (int value = xMin; value <= xMax; value++) {
            entities.add(axisSegment(ids, value, scale, 0));
            if (value != 0) {
                entities.add(tick(ids, new Vector3d(value * scale, 0, 0), X_AXIS_BLOCK));
            }
            if (value != 0) {
                entities.add(label(ids, new Vector3d(value * scale, labelOffset, 0), Integer.toString(value)));
            }
        }

        int zMin = (int) Math.ceil(settings.zMin());
        int zMax = (int) Math.floor(settings.zMax());
        for (int value = zMin; value <= zMax; value++) {
            entities.add(axisSegment(ids, value, scale, 2));
            if (value != 0) {
                entities.add(tick(ids, new Vector3d(0, 0, value * scale), Z_AXIS_BLOCK));
            }
            if (value != 0) {
                entities.add(label(ids, new Vector3d(0, labelOffset, value * scale), Integer.toString(value)));
            }
        }

        int yMin = (int) Math.ceil(settings.yMin());
        int yMax = (int) Math.floor(settings.yMax());
        for (int value = yMax; value >= yMin; value--) {
            entities.add(axisSegment(ids, value, scale, 1));
            if (value != 0) {
                entities.add(tick(ids, new Vector3d(0, value * scale, 0), Y_AXIS_BLOCK));
            }
            if (value != 0) {
                entities.add(label(ids, new Vector3d(labelOffset, value * scale, 0), Integer.toString(value)));
            }
        }

        entities.add(tick(ids, new Vector3d(0, 0, 0), ORIGIN_BLOCK));
        entities.add(label(ids, new Vector3d((settings.xMax() + 0.5) * scale, labelOffset, 0), "X"));
        entities.add(label(ids, new Vector3d(labelOffset, (settings.yMax() + 0.5) * scale, 0), "Y"));
        entities.add(label(ids, new Vector3d(0, labelOffset, (settings.zMax() + 0.5) * scale), "Z"));
        entities.add(label(ids, new Vector3d(labelOffset, labelOffset, 0), "0"));
        return List.copyOf(entities);
    }

    private static BlockDisplayEntity axisSegment(EntityIdAllocator ids, int coordinate, double scale, int axis) {
        Vector3d center = new Vector3d();
        Vector3d size = new Vector3d(AXIS_THICKNESS, AXIS_THICKNESS, AXIS_THICKNESS);
        if (axis == 0) {
            center.x = coordinate * scale;
            size.x = scale;
            return cuboid(ids, center, size, X_AXIS_BLOCK);
        } else if (axis == 1) {
            center.y = coordinate * scale;
            size.y = scale;
            return cuboid(ids, center, size, Y_AXIS_BLOCK);
        } else {
            center.z = coordinate * scale;
            size.z = scale;
            return cuboid(ids, center, size, Z_AXIS_BLOCK);
        }
    }

    private static BlockDisplayEntity tick(EntityIdAllocator ids, Vector3d position, String blockState) {
        return cuboid(ids, position, new Vector3d(TICK_SIZE, TICK_SIZE, TICK_SIZE), blockState);
    }

    private static BlockDisplayEntity cuboid(EntityIdAllocator ids, Vector3d center, Vector3d size, String blockState) {
        Vector3d localOrigin = size.mul(-0.5, new Vector3d());
        Matrix4d transform = new Matrix4d().translation(localOrigin).scale(size);
        return new BlockDisplayEntity(ids.next(), UUID.randomUUID(), center, blockState, transform);
    }

    private static TextDisplayEntity label(EntityIdAllocator ids, Vector3d position, String text) {
        Matrix4d transform = new Matrix4d().scale(LABEL_SCALE);
        return new TextDisplayEntity(
                ids.next(),
                UUID.randomUUID(),
                position,
                text,
                0x00000000,
                255,
                null,
                0,
                TextDisplayEntity.BILLBOARD_CENTER,
                transform
        );
    }
}
