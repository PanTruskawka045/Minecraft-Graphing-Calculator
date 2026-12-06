package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundSystemChatPacket(String message, Integer rgb, boolean overlay) implements ClientBoundPacket {
    public ClientBoundSystemChatPacket(String message, boolean overlay) {
        this(message, null, overlay);
    }

    public static ClientBoundSystemChatPacket colored(String message, int rgb, boolean overlay) {
        return new ClientBoundSystemChatPacket(message, rgb & 0xFFFFFF, overlay);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT;
    }

    @Override
    public void serialize(ByteBuf out) {
        if (rgb == null) {
            PacketCodec.writeLiteralComponent(out, message);
        } else {
            PacketCodec.writeColoredLiteralComponent(out, message, rgb);
        }
        out.writeBoolean(overlay);
    }
}
