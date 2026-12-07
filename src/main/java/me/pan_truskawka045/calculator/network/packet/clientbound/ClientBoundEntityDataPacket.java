package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.network.metadata.DisplayMetadataWriter;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundEntityDataPacket(Entity entity, int billboard, int brightness, float viewRange,
                                         int lineWidth, float minimumDisplaySize) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entity.entityId());
        if (entity instanceof TextDisplayEntity textDisplay) {
            DisplayMetadataWriter.writeTextDisplayMetadata(out, textDisplay, billboard, brightness, viewRange, lineWidth, minimumDisplaySize);
        } else if (entity instanceof BlockDisplayEntity blockDisplay) {
            DisplayMetadataWriter.writeBlockDisplayMetadata(out, blockDisplay, billboard, brightness, viewRange, minimumDisplaySize);
        }
        DisplayMetadataWriter.eof(out);
    }
}
