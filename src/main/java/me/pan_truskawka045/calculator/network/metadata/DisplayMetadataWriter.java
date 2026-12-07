package me.pan_truskawka045.calculator.network.metadata;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.entity.DisplayEntity;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.registry.BlockStateIds;
import org.joml.Matrix3d;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class DisplayMetadataWriter {
    private DisplayMetadataWriter() {
    }

    public static void writeTextDisplayMetadata(ByteBuf out, TextDisplayEntity entity, int billboard, int brightness,
                                                float viewRange, int lineWidth, float minimumDisplaySize) {
        writeDisplayBaseMetadata(out, entity, billboard, brightness, viewRange, minimumDisplaySize);
        componentLiteral(out, EntityMetadataIds.TEXT_TEXT, entity.text(), entity.textColorRgb());
        intValue(out, EntityMetadataIds.TEXT_LINE_WIDTH, lineWidth);
        intValue(out, EntityMetadataIds.TEXT_BACKGROUND_COLOR, entity.backgroundArgb());
        byteValue(out, EntityMetadataIds.TEXT_OPACITY, entity.textOpacity());
        byteValue(out, EntityMetadataIds.TEXT_STYLE_FLAGS, entity.styleFlags());
    }

    public static void writeBlockDisplayMetadata(ByteBuf out, BlockDisplayEntity entity, int billboard, int brightness,
                                                 float viewRange, float minimumDisplaySize) {
        writeDisplayBaseMetadata(out, entity, billboard, brightness, viewRange, minimumDisplaySize);
        blockState(out, EntityMetadataIds.BLOCK_DISPLAY_BLOCK_STATE, BlockStateIds.idFor(entity.blockState()));
    }

    private static void writeDisplayBaseMetadata(ByteBuf out, DisplayEntity entity, int billboard, int brightness,
                                                  float viewRange, float minimumDisplaySize) {
        DisplayTransform decomposition = decomposeDisplayTransform(entity.transform());

        vector3(out, EntityMetadataIds.DISPLAY_TRANSLATION,
                (float) decomposition.translation().x, (float) decomposition.translation().y, (float) decomposition.translation().z);
        vector3(out, EntityMetadataIds.DISPLAY_SCALE,
                safeScale(decomposition.scale().x), safeScale(decomposition.scale().y), safeScale(decomposition.scale().z));
        quaternion(out, EntityMetadataIds.DISPLAY_LEFT_ROTATION, decomposition.leftRotation());
        quaternion(out, EntityMetadataIds.DISPLAY_RIGHT_ROTATION, decomposition.rightRotation());
        byteValue(out, EntityMetadataIds.DISPLAY_BILLBOARD, billboard);
        intValue(out, EntityMetadataIds.DISPLAY_BRIGHTNESS, brightness);
        floatValue(out, EntityMetadataIds.DISPLAY_VIEW_RANGE, viewRange);
        floatValue(out, EntityMetadataIds.DISPLAY_WIDTH, Math.max(minimumDisplaySize, safeScale(decomposition.scale().x)));
        floatValue(out, EntityMetadataIds.DISPLAY_HEIGHT, Math.max(minimumDisplaySize, safeScale(decomposition.scale().y)));
    }

    private static DisplayTransform decomposeDisplayTransform(Matrix4d transform) {
        Vector3d translation = transform.getTranslation(new Vector3d());
        Vector3d xColumn = new Vector3d(transform.m00(), transform.m01(), transform.m02());
        Vector3d yColumn = new Vector3d(transform.m10(), transform.m11(), transform.m12());
        Vector3d zColumn = new Vector3d(transform.m20(), transform.m21(), transform.m22());
        double zScale = zColumn.length();
        if (!Double.isFinite(zScale) || zScale == 0.0) {
            zScale = 1.0;
            zColumn.set(0.0, 0.0, 1.0);
        }

        Vector3d xAxis = xColumn.lengthSquared() == 0.0 ? new Vector3d(1.0, 0.0, 0.0) : xColumn.normalize(new Vector3d());
        Vector3d zAxis = zColumn.normalize(new Vector3d());
        Vector3d yAxis = zAxis.cross(xAxis, new Vector3d());
        if (yAxis.lengthSquared() == 0.0) {
            yAxis.set(0.0, 1.0, 0.0);
        } else {
            yAxis.normalize();
        }
        xAxis = yAxis.cross(zAxis, new Vector3d()).normalize();

        double a = xColumn.dot(xAxis);
        double b = yColumn.dot(xAxis);
        double c = xColumn.dot(yAxis);
        double d = yColumn.dot(yAxis);
        Svd2d svd = svd2d(a, b, c, d);

        double u00 = svd.u00();
        double u01 = svd.u01();
        double u10 = svd.u10();
        double u11 = svd.u11();
        Matrix3d leftMatrix = new Matrix3d(
                xAxis.x * u00 + yAxis.x * u10, xAxis.y * u00 + yAxis.y * u10, xAxis.z * u00 + yAxis.z * u10,
                xAxis.x * u01 + yAxis.x * u11, xAxis.y * u01 + yAxis.y * u11, xAxis.z * u01 + yAxis.z * u11,
                zAxis.x, zAxis.y, zAxis.z
        );
        Quaterniond leftRotation = leftMatrix.getNormalizedRotation(new Quaterniond());

        double r00 = svd.v00();
        double r01 = svd.v10();
        double r10 = svd.v01();
        double r11 = svd.v11();
        Matrix3d rightMatrix = new Matrix3d(
                r00, r10, 0.0,
                r01, r11, 0.0,
                0.0, 0.0, 1.0
        );
        Quaterniond rightRotation = rightMatrix.getNormalizedRotation(new Quaterniond());
        return new DisplayTransform(translation, new Vector3d(svd.sx(), svd.sy(), zScale), leftRotation, rightRotation);
    }

    private static Svd2d svd2d(double a, double b, double c, double d) {
        double ata00 = a * a + c * c;
        double ata01 = a * b + c * d;
        double ata11 = b * b + d * d;
        double trace = ata00 + ata11;
        double delta = Math.hypot(ata00 - ata11, 2.0 * ata01);
        double lambda1 = Math.max(0.0, (trace + delta) * 0.5);
        double lambda2 = Math.max(0.0, (trace - delta) * 0.5);
        double sx = Math.sqrt(lambda1);
        double sy = Math.sqrt(lambda2);

        double v0x;
        double v0y;
        if (Math.abs(ata01) > 1.0e-12 || Math.abs(lambda1 - ata00) > 1.0e-12) {
            v0x = ata01;
            v0y = lambda1 - ata00;
        } else {
            v0x = 1.0;
            v0y = 0.0;
        }
        double length = Math.hypot(v0x, v0y);
        v0x /= length;
        v0y /= length;
        double v1x = -v0y;
        double v1y = v0x;

        double u0x = sx <= 1.0e-12 ? 1.0 : (a * v0x + b * v0y) / sx;
        double u0y = sx <= 1.0e-12 ? 0.0 : (c * v0x + d * v0y) / sx;
        double u1x = sy <= 1.0e-12 ? -u0y : (a * v1x + b * v1y) / sy;
        double u1y = sy <= 1.0e-12 ? u0x : (c * v1x + d * v1y) / sy;
        double u0Length = Math.hypot(u0x, u0y);
        u0x /= u0Length;
        u0y /= u0Length;
        double u1Length = Math.hypot(u1x, u1y);
        u1x /= u1Length;
        u1y /= u1Length;

        return new Svd2d(sx, sy, u0x, u1x, u0y, u1y, v0x, v1x, v0y, v1y);
    }

    public static void eof(ByteBuf out) {
        out.writeByte(255);
    }

    private static void byteValue(ByteBuf out, int index, int value) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.BYTE);
        out.writeByte(value);
    }

    private static void intValue(ByteBuf out, int index, int value) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.INT);
        VarIntCodec.write(out, value);
    }

    private static void floatValue(ByteBuf out, int index, float value) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.FLOAT);
        out.writeFloat(value);
    }

    private static void vector3(ByteBuf out, int index, float x, float y, float z) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.VECTOR3);
        out.writeFloat(x);
        out.writeFloat(y);
        out.writeFloat(z);
    }

    private static void quaternion(ByteBuf out, int index, Quaterniond value) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.QUATERNION);
        out.writeFloat(cleanFloat(value.x));
        out.writeFloat(cleanFloat(value.y));
        out.writeFloat(cleanFloat(value.z));
        out.writeFloat(cleanFloat(value.w));
    }

    private static void blockState(ByteBuf out, int index, int blockStateId) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.BLOCK_STATE);
        VarIntCodec.write(out, blockStateId);
    }

    private static void componentLiteral(ByteBuf out, int index, String text, Integer rgb) {
        out.writeByte(index);
        VarIntCodec.write(out, EntityDataSerializerIds.COMPONENT);
        if (rgb == null) {
            PacketCodec.writeLiteralComponent(out, text);
        } else {
            PacketCodec.writeColoredLiteralComponent(out, text, rgb);
        }
    }

    private static float safeScale(double value) {
        if (!Double.isFinite(value)) {
            return 1.0f;
        }
        return (float) Math.max(0.001, Math.abs(value));
    }

    private static float cleanFloat(double value) {
        return Math.abs(value) < 1.0e-12 ? 0.0f : (float) value;
    }

    private record DisplayTransform(Vector3d translation, Vector3d scale, Quaterniond leftRotation,
                                    Quaterniond rightRotation) {
    }

    private record Svd2d(
            double sx,
            double sy,
            double u00,
            double u01,
            double u10,
            double u11,
            double v00,
            double v01,
            double v10,
            double v11
    ) {
    }
}
