package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPongResponsePacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundStatusResponsePacket;
import me.pan_truskawka045.calculator.network.packet.serverbound.ServerBoundIntentionPacket;
import me.pan_truskawka045.calculator.network.packet.serverbound.ServerBoundPingRequestPacket;
import me.pan_truskawka045.calculator.network.packet.serverbound.ServerBoundStatusRequestPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MinecraftHandshakeStatusHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftHandshakeStatusHandler.class);

    private final MinecraftConnection connection;

    void handleHandshake(ChannelHandlerContext ctx, int packetId, ByteBuf packet) {
        switch (packetId) {
            case ProtocolRegistry.Handshake.SERVERBOUND_INTENTION -> {
                ServerBoundIntentionPacket intention = ServerBoundIntentionPacket.deserialize(packet);
                connection.clientProtocol = intention.protocol();
                LOGGER.info("Handshake protocol={} host={} port={} nextState={}",
                        intention.protocol(), intention.host(), intention.port(), intention.nextState());
                switch (intention.nextState()) {
                    case 1 -> connection.state = ConnectionState.STATUS;
                    case 2 -> connection.state = ConnectionState.LOGIN;
                    default -> {
                        LOGGER.warn("Unsupported next state {}", intention.nextState());
                        ctx.close();
                    }
                }
            }
            default -> LOGGER.warn("Unknown handshake packet id {}", packetId);
        }
    }

    void handleStatus(ChannelHandlerContext ctx, int packetId, ByteBuf packet) {
        switch (packetId) {
            case ProtocolRegistry.Status.SERVERBOUND_STATUS_REQUEST -> {
                ServerBoundStatusRequestPacket.deserialize(packet);
                connection.player.sendPacket(new ClientBoundStatusResponsePacket(connection.statusJson()));
            }
            case ProtocolRegistry.Status.SERVERBOUND_PING_REQUEST -> {
                ServerBoundPingRequestPacket ping = ServerBoundPingRequestPacket.deserialize(packet);
                connection.player.sendPacket(new ClientBoundPongResponsePacket(ping.payload()));
            }
            default -> LOGGER.warn("Unknown status packet id {}", packetId);
        }
    }
}
