package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.dialog.GraphDialogPayload;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityLocation;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundAddEntityPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundAnimatePacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEmptyEntityDataPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEntityPositionSyncPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayerInfoRemovePacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayerInfoUpdatePacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundRemoveEntitiesPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundRotateHeadPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundShowDialogPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundSystemChatPacket;
import me.pan_truskawka045.calculator.server.SceneUpdate;
import org.joml.Vector3d;

import java.util.List;
import java.util.UUID;

public final class Player extends Entity {
    private static final UUID UNKNOWN_UUID = new UUID(0L, 0L);

    private final MinecraftConnection connection;
    private volatile ChannelHandlerContext context;
    @Getter
    @Setter
    @Accessors(fluent = true)
    private volatile LoginProfile profile;

    Player(int entityId, MinecraftConnection connection, EntityLocation location) {
        super(entityId, UNKNOWN_UUID, "minecraft:player", location);
        this.connection = connection;
    }

    public String name() {
        LoginProfile currentProfile = profile;
        return currentProfile == null ? "unknown" : currentProfile.name();
    }

    @Override
    public UUID uuid() {
        LoginProfile currentProfile = profile;
        return currentProfile == null ? super.uuid() : currentProfile.uuid();
    }

    public boolean isOnline() {
        ChannelHandlerContext currentContext = context;
        return currentContext != null && currentContext.channel().isActive();
    }

    public void sendMessage(String message) {
        sendMessage(message, false);
    }

    public void sendMessage(String message, boolean overlay) {
        sendPacket(new ClientBoundSystemChatPacket(message, null, overlay));
    }

    public void sendMessageLater(String message) {
        ChannelHandlerContext currentContext = context;
        if (currentContext != null && currentContext.channel().isActive()) {
            currentContext.executor().execute(() -> sendMessage(message));
        }
    }

    public void sendColoredMessage(String message, int rgb) {
        sendPacket(new ClientBoundSystemChatPacket(message, rgb, false));
    }

    public void showDialog(EquationDialog dialog) {
        sendPacket(new ClientBoundShowDialogPacket(ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG, GraphDialogPayload.toTag(dialog)));
    }

    public void showPlayer(Player other) {
        LoginProfile otherProfile = other.profile();
        if (other == this || otherProfile == null) {
            return;
        }
        sendPacket(new ClientBoundPlayerInfoUpdatePacket(0xFF, List.of(
                new ClientBoundPlayerInfoUpdatePacket.Entry(otherProfile, null, 1, true, 0, null, 0, true))));
        sendPacket(new ClientBoundAddEntityPacket(other, 0.0, 0.0, 0.0, other.yaw(), 0));
        sendPacket(new ClientBoundEmptyEntityDataPacket(other.entityId()));
        sendPacket(new ClientBoundEntityPositionSyncPacket(other, 0.0, 0.0, 0.0, true));
        sendPacket(new ClientBoundRotateHeadPacket(other));
    }

    public void hidePlayer(Player other) {
        LoginProfile otherProfile = other.profile();
        if (other == this || otherProfile == null) {
            return;
        }
        sendPacket(new ClientBoundRemoveEntitiesPacket(List.of(other.entityId())));
        sendPacket(new ClientBoundPlayerInfoRemovePacket(List.of(otherProfile.uuid())));
    }

    public void syncPlayerPosition(Player other, boolean onGround) {
        if (other != this && other.profile() != null) {
            sendPacket(new ClientBoundEntityPositionSyncPacket(other, 0.0, 0.0, 0.0, onGround));
            sendPacket(new ClientBoundRotateHeadPacket(other));
        }
    }

    public void syncPlayerAnimation(Player other, int action) {
        if (other != this && other.profile() != null) {
            sendPacket(new ClientBoundAnimatePacket(other.entityId(), action));
        }
    }

    public void refreshScene(SceneUpdate update) {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.sendSharedSceneUpdate(update);
        } else {
            currentContext.executor().execute(() -> connection.sendSharedSceneUpdate(update));
        }
    }

    public void refreshCurrentScene() {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.sendSharedCurrentScene();
        } else {
            currentContext.executor().execute(connection::sendSharedCurrentScene);
        }
    }

    public void refreshCurrentSceneLater() {
        ChannelHandlerContext currentContext = context;
        if (currentContext != null && currentContext.channel().isActive()) {
            currentContext.executor().execute(this::refreshCurrentScene);
        }
    }

    public String packetDebugReport() {
        return connection.packetDebugReport();
    }

    public void sendPacket(ClientBoundPacket packet) {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            return;
        }
        ByteBuf buffer = packet.toByteBuf();
        if (currentContext.executor().inEventLoop()) {
            writePacket(currentContext, buffer);
        } else {
            try {
                currentContext.executor().execute(() -> writePacket(currentContext, buffer));
            } catch (RuntimeException e) {
                buffer.release();
                throw e;
            }
        }
    }

    private void writePacket(ChannelHandlerContext currentContext, ByteBuf buffer) {
        if (!currentContext.channel().isActive()) {
            buffer.release();
            return;
        }
        connection.outboundPacketsSent++;
        currentContext.writeAndFlush(buffer);
    }

    public void disconnect(String message) {
        ChannelHandlerContext currentContext = context;
        if (currentContext != null && currentContext.channel().isActive()) {
            currentContext.executor().execute(() -> connection.playDisconnect(currentContext, message));
        }
    }

    void attach(ChannelHandlerContext context) {
        this.context = context;
    }

    void detach() {
        this.context = null;
    }

    void moveTo(double x, double y, double z, float yaw, float pitch) {
        location(new EntityLocation(new Vector3d(x, y, z), yaw, pitch));
    }
}
