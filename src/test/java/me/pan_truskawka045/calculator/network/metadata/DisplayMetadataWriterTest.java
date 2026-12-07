package me.pan_truskawka045.calculator.network.metadata;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEntityDataPacket;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisplayMetadataWriterTest {
    @Test
    void textDisplayMetadataUsesPaper12111IndicesAndSerializers() {
        TextDisplayEntity entity = new TextDisplayEntity(5, UUID.randomUUID(), new Vector3d(), "A", 0xAA112233,
            new Matrix4d().translation(1.0, 2.0, 3.0).scale(2.0, 0.5, 1.0));

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA, VarIntCodec.read(packet));
        assertEquals(5, VarIntCodec.read(packet));

        assertEntryHeader(packet, EntityMetadataIds.DISPLAY_TRANSLATION, EntityDataSerializerIds.VECTOR3);
        assertEquals(1.0f, packet.readFloat());
        assertEquals(2.0f, packet.readFloat());
        assertEquals(3.0f, packet.readFloat());

        assertEntryHeader(packet, EntityMetadataIds.DISPLAY_SCALE, EntityDataSerializerIds.VECTOR3);
        assertEquals(2.0f, packet.readFloat());
        assertEquals(0.5f, packet.readFloat());
        assertEquals(1.0f, packet.readFloat());

        assertEntryHeader(packet, EntityMetadataIds.DISPLAY_LEFT_ROTATION, EntityDataSerializerIds.QUATERNION);
        assertEquals(0.0f, packet.readFloat());
        assertEquals(0.0f, packet.readFloat());
        assertEquals(0.0f, packet.readFloat());
        assertEquals(1.0f, packet.readFloat());

        assertEntryHeader(packet, EntityMetadataIds.DISPLAY_RIGHT_ROTATION, EntityDataSerializerIds.QUATERNION);
        assertEquals(0.0f, packet.readFloat());
        assertEquals(0.0f, packet.readFloat());
        assertEquals(0.0f, packet.readFloat());
        assertEquals(1.0f, packet.readFloat());

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_TEXT);
        assertEquals(EntityDataSerializerIds.COMPONENT, VarIntCodec.read(packet));
        assertEquals(8, packet.readUnsignedByte());
        assertEquals(1, packet.readUnsignedShort());
        assertEquals('A', packet.readByte());

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_BACKGROUND_COLOR);
        assertEquals(EntityDataSerializerIds.INT, VarIntCodec.read(packet));
        assertEquals(0xAA112233, VarIntCodec.read(packet));

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_OPACITY);
        assertEquals(EntityDataSerializerIds.BYTE, VarIntCodec.read(packet));
        assertEquals(255, packet.readUnsignedByte());
    }

    @Test
    void displayMetadataUsesValuesProvidedByThePacketCreator() {
        TextDisplayEntity entity = new TextDisplayEntity(11, UUID.randomUUID(), new Vector3d(), "A", 0,
                new Matrix4d().scale(0.2));
        ByteBuf packet = new ClientBoundEntityDataPacket(entity, 2, 42, 3.5f, 80, 0.7f).toByteBuf();
        try {
            VarIntCodec.read(packet);
            VarIntCodec.read(packet);
            skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_BILLBOARD);
            assertEquals(EntityDataSerializerIds.BYTE, VarIntCodec.read(packet));
            assertEquals(2, packet.readUnsignedByte());
            skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_BRIGHTNESS);
            assertEquals(EntityDataSerializerIds.INT, VarIntCodec.read(packet));
            assertEquals(42, VarIntCodec.read(packet));
            skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_VIEW_RANGE);
            assertEquals(EntityDataSerializerIds.FLOAT, VarIntCodec.read(packet));
            assertEquals(3.5f, packet.readFloat());
            skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_WIDTH);
            assertEquals(EntityDataSerializerIds.FLOAT, VarIntCodec.read(packet));
            assertEquals(0.7f, packet.readFloat());
            skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_HEIGHT);
            assertEquals(EntityDataSerializerIds.FLOAT, VarIntCodec.read(packet));
            assertEquals(0.7f, packet.readFloat());
            skipEntriesUntil(packet, EntityMetadataIds.TEXT_LINE_WIDTH);
            assertEquals(EntityDataSerializerIds.INT, VarIntCodec.read(packet));
            assertEquals(80, VarIntCodec.read(packet));
        } finally {
            packet.release();
        }
    }

    @Test
    void textDisplayMetadataUsesConfiguredTextOpacity() {
        TextDisplayEntity entity = new TextDisplayEntity(7, UUID.randomUUID(), new Vector3d(), "A", 0xAA112233, 0,
            new Matrix4d());

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();
        VarIntCodec.read(packet);
        VarIntCodec.read(packet);

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_OPACITY);
        assertEquals(EntityDataSerializerIds.BYTE, VarIntCodec.read(packet));
        assertEquals(0, packet.readUnsignedByte());
    }

    @Test
    void textDisplayMetadataUsesConfiguredStyleFlags() {
        TextDisplayEntity entity = new TextDisplayEntity(9, UUID.randomUUID(), new Vector3d(), " ", 0xFFFF0000, 255,
            null, 0x08, new Matrix4d());

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();
        VarIntCodec.read(packet);
        VarIntCodec.read(packet);

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_STYLE_FLAGS);
        assertEquals(EntityDataSerializerIds.BYTE, VarIntCodec.read(packet));
        assertEquals(0x08, packet.readUnsignedByte());
    }

    @Test
    void textDisplayMetadataUsesConfiguredBillboard() {
        TextDisplayEntity entity = new TextDisplayEntity(10, UUID.randomUUID(), new Vector3d(), "A", 0, 255,
            null, 0, TextDisplayEntity.BILLBOARD_CENTER, new Matrix4d());

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();
        VarIntCodec.read(packet);
        VarIntCodec.read(packet);

        skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_BILLBOARD);
        assertEquals(EntityDataSerializerIds.BYTE, VarIntCodec.read(packet));
        assertEquals(TextDisplayEntity.BILLBOARD_CENTER, packet.readUnsignedByte());
    }

    @Test
    void textDisplayMetadataCanWriteRgbColoredTextComponent() {
        TextDisplayEntity entity = new TextDisplayEntity(8, UUID.randomUUID(), new Vector3d(), "█", 0, 255, 0xFF0000,
            new Matrix4d());

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();
        VarIntCodec.read(packet);
        VarIntCodec.read(packet);

        skipEntriesUntil(packet, EntityMetadataIds.TEXT_TEXT);
        assertEquals(EntityDataSerializerIds.COMPONENT, VarIntCodec.read(packet));
        NbtCodec.Compound component = NbtCodec.readOptionalRootCompound(packet);
        assertEquals("█", NbtCodec.stringValue(component, "text"));
        assertEquals("#ff0000", NbtCodec.stringValue(component, "color"));
    }

    @Test
    void textDisplayMetadataIncludesLeftRotationQuaternion() {
        Matrix4d transform = new Matrix4d().translation(0.0, 0.0, 0.0).rotateY(Math.PI / 2.0);
        TextDisplayEntity entity = new TextDisplayEntity(6, UUID.randomUUID(), new Vector3d(), "R", 0, transform);

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();
        VarIntCodec.read(packet);
        VarIntCodec.read(packet);

        skipEntriesUntil(packet, EntityMetadataIds.DISPLAY_LEFT_ROTATION);
        assertEquals(EntityDataSerializerIds.QUATERNION, VarIntCodec.read(packet));
        Quaterniond expected = transform.getNormalizedRotation(new Quaterniond());
        assertEquals((float) expected.x, packet.readFloat());
        assertEquals((float) expected.y, packet.readFloat());
        assertEquals((float) expected.z, packet.readFloat());
        assertEquals((float) expected.w, packet.readFloat());
    }

    private static void assertEntryHeader(ByteBuf packet, int expectedIndex, int expectedSerializer) {
        assertEquals(expectedIndex, packet.readUnsignedByte());
        assertEquals(expectedSerializer, VarIntCodec.read(packet));
    }

    private static void skipEntriesUntil(ByteBuf packet, int wantedIndex) {
        while (true) {
            int index = packet.readUnsignedByte();
            if (index == wantedIndex) {
                return;
            }
            int serializer = VarIntCodec.read(packet);
            switch (serializer) {
                case EntityDataSerializerIds.BYTE -> packet.skipBytes(1);
                case EntityDataSerializerIds.INT -> VarIntCodec.read(packet);
                case EntityDataSerializerIds.FLOAT -> packet.skipBytes(4);
                case EntityDataSerializerIds.VECTOR3 -> packet.skipBytes(12);
                case EntityDataSerializerIds.QUATERNION -> packet.skipBytes(16);
                case EntityDataSerializerIds.COMPONENT -> {
                    packet.skipBytes(1);
                    int length = packet.readUnsignedShort();
                    packet.skipBytes(length);
                }
                default -> throw new AssertionError("Unexpected serializer " + serializer + " at index " + index);
            }
        }
    }
}
