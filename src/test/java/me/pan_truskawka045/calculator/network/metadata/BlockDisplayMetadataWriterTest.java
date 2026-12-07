package me.pan_truskawka045.calculator.network.metadata;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEntityDataPacket;
import me.pan_truskawka045.calculator.network.registry.BlockStateIds;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlockDisplayMetadataWriterTest {
    @Test
    void blockDisplayMetadataWritesBlockStateEntry() {
        BlockDisplayEntity entity = new BlockDisplayEntity(9, UUID.randomUUID(), new Vector3d(), "minecraft:white_concrete",
            new Matrix4d().translation(1.0, 0.0, 0.0).scale(4.0, 0.25, 0.25));

        ByteBuf packet = new ClientBoundEntityDataPacket(entity, 0, -1, 1.0f, 200, 0.1f).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA, VarIntCodec.read(packet));
        assertEquals(9, VarIntCodec.read(packet));
        skipEntriesUntil(packet, EntityMetadataIds.BLOCK_DISPLAY_BLOCK_STATE);
        assertEquals(EntityDataSerializerIds.BLOCK_STATE, VarIntCodec.read(packet));
        assertEquals(BlockStateIds.WHITE_CONCRETE, VarIntCodec.read(packet));
    }

    @Test
    void unknownBlockStateFailsLoudly() {
        BlockDisplayEntity entity = new BlockDisplayEntity(9, UUID.randomUUID(), new Vector3d(), "minecraft:unknown",
            new Matrix4d());

        assertThrows(IllegalArgumentException.class, () -> new ClientBoundEntityDataPacket(entity, 0, -1, 1.0f, 200, 0.1f).toByteBuf());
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
                case EntityDataSerializerIds.INT, EntityDataSerializerIds.BLOCK_STATE -> VarIntCodec.read(packet);
                case EntityDataSerializerIds.FLOAT -> packet.skipBytes(4);
                case EntityDataSerializerIds.VECTOR3 -> packet.skipBytes(12);
                case EntityDataSerializerIds.QUATERNION -> packet.skipBytes(16);
                default -> throw new AssertionError("Unexpected serializer " + serializer + " at index " + index);
            }
        }
    }
}
