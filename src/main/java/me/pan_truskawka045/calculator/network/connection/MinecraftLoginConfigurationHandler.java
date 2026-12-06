package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.serverbound.*;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.server.ServerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MinecraftLoginConfigurationHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftLoginConfigurationHandler.class);

    private final MinecraftConnection connection;

    void handleLogin(ChannelHandlerContext ctx, int packetId, ByteBuf packet) {
        switch (packetId) {
            case ProtocolRegistry.Login.SERVERBOUND_HELLO -> {
                ServerBoundHelloPacket hello = ServerBoundHelloPacket.deserialize(packet);
                connection.profile = LoginProfile.offline(hello.name());
                connection.player.profile(connection.profile);
                LOGGER.info("Login hello name={} uuid={}", connection.profile.name(), connection.profile.uuid());
                if (connection.clientProtocol != ServerConfig.PROTOCOL_VERSION) {
                    connection.loginDisconnect(ctx, "Expected protocol " + ServerConfig.PROTOCOL_VERSION
                                                    + " for Minecraft " + ServerConfig.MINECRAFT_VERSION);
                    return;
                }
                connection.writePacket(ctx, ProtocolRegistry.Login.CLIENTBOUND_LOGIN_FINISHED,
                        out -> PacketCodec.writeGameProfile(out, connection.profile));
            }
            case ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED -> {
                ServerBoundLoginAcknowledgedPacket.deserialize(packet);
                LOGGER.info("Login acknowledged by {}", connection.profile == null ? "unknown" : connection.profile.name());
                connection.state = ConnectionState.CONFIGURATION;
                connection.sendSelectKnownPacks(ctx);
            }
            default -> LOGGER.warn("Unknown login packet id {}", packetId);
        }
    }

    void handleConfiguration(ChannelHandlerContext ctx, int packetId, ByteBuf packet) {
        switch (packetId) {
            case ProtocolRegistry.Configuration.SERVERBOUND_FINISH_CONFIGURATION -> {
                ServerBoundFinishConfigurationPacket.deserialize(packet);
                LOGGER.info("Client finished configuration; entering play bootstrap");
                connection.state = ConnectionState.PLAY;
                connection.sendPlayBootstrap(ctx);
                connection.markOnline();
                connection.scheduleKeepAlive(ctx);
            }
            case ProtocolRegistry.Configuration.SERVERBOUND_CLIENT_INFORMATION -> {
                ServerBoundClientInformationPacket.deserialize(packet);
                LOGGER.debug("Received client information during configuration");
            }
            case ProtocolRegistry.Configuration.SERVERBOUND_KEEP_ALIVE -> {
                ServerBoundKeepAlivePacket keepAlivePacket = ServerBoundKeepAlivePacket.deserialize(packet);
                if (connection.keepAlive.accept(keepAlivePacket.id())) {
                    LOGGER.debug("Configuration keep alive response {}", keepAlivePacket.id());
                } else {
                    LOGGER.warn("Unexpected configuration keep alive response {}", keepAlivePacket.id());
                }
            }
            case ProtocolRegistry.Configuration.SERVERBOUND_SELECT_KNOWN_PACKS -> {
                ServerBoundSelectKnownPacksPacket knownPacks = ServerBoundSelectKnownPacksPacket.deserialize(packet);
                for (KnownPack knownPack : knownPacks.knownPacks()) {
                    LOGGER.debug("Client selected known pack {}", knownPack);
                }
                connection.waitingForKnownPacks = false;
                connection.sendMinimalRegistryData(ctx);
                connection.sendMinimalConfiguration(ctx);
            }
            default -> LOGGER.warn("Unknown configuration packet id {}", packetId);
        }
    }
}
