package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityLocation;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientboundCommonPackets;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientboundPlayPackets;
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
        sendPacket(ClientboundPlayPackets.systemChat(message, overlay));
    }

    public void sendMessageLater(String message) {
        ChannelHandlerContext currentContext = context;
        if (currentContext != null && currentContext.channel().isActive()) {
            currentContext.executor().execute(() -> sendMessage(message));
        }
    }

    public void sendColoredMessage(String message, int rgb) {
        sendPacket(ClientboundPlayPackets.coloredSystemChat(message, rgb, false));
    }

    public void showDialog(EquationDialog dialog) {
        sendPacket(ClientboundCommonPackets.showGraphDialogPlay(dialog));
    }

    public void showPlayer(Player other) {
        LoginProfile otherProfile = other.profile();
        if (other == this || otherProfile == null) {
            return;
        }
        sendPacket(ClientboundPlayPackets.playerInfoUpdate(otherProfile));
        sendPacket(ClientboundPlayPackets.addEntity(other));
        sendPacket(ClientboundPlayPackets.emptyEntityData(other.entityId()));
        sendPacket(ClientboundPlayPackets.entityPositionSync(other, true));
        sendPacket(ClientboundPlayPackets.rotateHead(other));
    }

    public void hidePlayer(Player other) {
        LoginProfile otherProfile = other.profile();
        if (other == this || otherProfile == null) {
            return;
        }
        sendPacket(ClientboundPlayPackets.removeEntities(List.of(other.entityId())));
        sendPacket(ClientboundPlayPackets.playerInfoRemove(List.of(otherProfile.uuid())));
    }

    public void syncPlayerPosition(Player other, boolean onGround) {
        if (other != this && other.profile() != null) {
            sendPacket(ClientboundPlayPackets.entityPositionSync(other, onGround));
            sendPacket(ClientboundPlayPackets.rotateHead(other));
        }
    }

    public void syncPlayerAnimation(Player other, int action) {
        if (other != this && other.profile() != null) {
            sendPacket(ClientboundPlayPackets.animate(other.entityId(), action));
        }
    }

    public void refreshScene(SceneUpdate update) {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.sendSharedSceneUpdate(currentContext, update);
        } else {
            currentContext.executor().execute(() -> connection.sendSharedSceneUpdate(currentContext, update));
        }
    }

    public void refreshCurrentScene() {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.sendSharedCurrentScene(currentContext);
        } else {
            currentContext.executor().execute(() -> connection.sendSharedCurrentScene(currentContext));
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

    public void sendPacket(ByteBuf packet) {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            ReferenceCountUtil.release(packet);
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.writeRawPacket(currentContext, packet);
        } else {
            currentContext.executor().execute(() -> connection.writeRawPacket(currentContext, packet));
        }
    }

    public void queuePacket(ByteBuf packet) {
        ChannelHandlerContext currentContext = context;
        if (currentContext == null || !currentContext.channel().isActive()) {
            ReferenceCountUtil.release(packet);
            return;
        }
        if (currentContext.executor().inEventLoop()) {
            connection.queueRawPacket(currentContext, packet);
        } else {
            currentContext.executor().execute(() -> connection.queueRawPacket(currentContext, packet));
        }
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
