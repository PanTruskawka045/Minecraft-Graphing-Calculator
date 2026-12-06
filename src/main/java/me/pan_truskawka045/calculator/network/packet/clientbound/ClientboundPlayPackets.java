package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.packet.CommandNode;
import me.pan_truskawka045.calculator.server.ServerConfig;

import java.util.Collection;
import java.util.UUID;

public final class ClientboundPlayPackets {
    private static final int DIFFICULTY_EASY = 1;

    private ClientboundPlayPackets() {
    }

    public static ByteBuf addEntity(Entity entity) {
        return new ClientBoundAddEntityPacket(entity).toByteBuf();
    }

    public static ByteBuf animate(int entityId, int action) {
        return new ClientBoundAnimatePacket(entityId, action).toByteBuf();
    }

    public static ByteBuf removeEntities(Collection<Integer> entityIds) {
        return new ClientBoundRemoveEntitiesPacket(entityIds).toByteBuf();
    }

    public static ByteBuf emptyEntityData(int entityId) {
        return new ClientBoundEmptyEntityDataPacket(entityId).toByteBuf();
    }

    public static ByteBuf entityData(Entity entity) {
        return new ClientBoundEntityDataPacket(entity).toByteBuf();
    }

    public static ByteBuf entityPositionSync(Entity entity, boolean onGround) {
        return new ClientBoundEntityPositionSyncPacket(entity, onGround).toByteBuf();
    }

    public static ByteBuf rotateHead(Entity entity) {
        return new ClientBoundRotateHeadPacket(entity).toByteBuf();
    }

    public static ByteBuf systemChat(String message, boolean overlay) {
        return new ClientBoundSystemChatPacket(message, overlay).toByteBuf();
    }

    public static ByteBuf coloredSystemChat(String message, int rgb, boolean overlay) {
        return ClientBoundSystemChatPacket.colored(message, rgb, overlay).toByteBuf();
    }

    public static ByteBuf serverData(String motd) {
        return new ClientBoundServerDataPacket(motd).toByteBuf();
    }

    public static ByteBuf changeDifficultyEasyUnlocked() {
        return new ClientBoundChangeDifficultyPacket(DIFFICULTY_EASY, false).toByteBuf();
    }

    public static ByteBuf setHeldSlot(int slot) {
        return new ClientBoundSetHeldSlotPacket(slot).toByteBuf();
    }

    public static ByteBuf setHealth(float health, int food, float saturation) {
        return new ClientBoundSetHealthPacket(health, food, saturation).toByteBuf();
    }

    public static ByteBuf emptyCursorItem() {
        return new ClientBoundEmptyCursorItemPacket().toByteBuf();
    }

    public static ByteBuf emptyPlayerInventoryMenu() {
        return new ClientBoundEmptyPlayerInventoryMenuPacket().toByteBuf();
    }

    public static ByteBuf commands() {
        return new ClientBoundCommandsPacket(new CommandNode[]{
                CommandNode.root(1),
                CommandNode.literal("graph", true, 2, 3, 4, 5, 8),
                CommandNode.literal("clear", true),
                CommandNode.literal("reset", true),
                CommandNode.literal("info", true),
                CommandNode.literal("set", false, 6),
                CommandNode.integerArgument("precision", false, 7),
                CommandNode.greedyStringArgument("equation", true),
                CommandNode.literal("debug", false, 9, 10, 11),
                CommandNode.literal("triangle", true),
                CommandNode.literal("axes", true),
                CommandNode.literal("packets", true)
        }).toByteBuf();
    }

    public static ByteBuf chunkBatchStart() {
        return new ClientBoundChunkBatchStartPacket().toByteBuf();
    }

    public static ByteBuf chunkBatchFinished(int batchSize) {
        return new ClientBoundChunkBatchFinishedPacket(batchSize).toByteBuf();
    }

    public static ByteBuf playerInfoUpdate(LoginProfile profile) {
        return new ClientBoundPlayerInfoUpdatePacket(profile).toByteBuf();
    }

    public static ByteBuf playerInfoRemove(Collection<UUID> profileIds) {
        return new ClientBoundPlayerInfoRemovePacket(profileIds).toByteBuf();
    }

    public static ByteBuf login(ServerConfig config, int playerEntityId) {
        return new ClientBoundLoginPacket(config, playerEntityId).toByteBuf();
    }

    public static ByteBuf playerAbilitiesCreativeFlying() {
        return new ClientBoundPlayerAbilitiesPacket(0x01 | 0x02 | 0x04 | 0x08, 0.05F, 0.1F).toByteBuf();
    }

    public static ByteBuf defaultSpawnPosition(int x, int y, int z, float yaw, float pitch) {
        return new ClientBoundDefaultSpawnPositionPacket(x, y, z, yaw, pitch).toByteBuf();
    }

    public static ByteBuf playerPosition(int teleportId, double x, double y, double z, float yaw, float pitch) {
        return new ClientBoundPlayerPositionPacket(teleportId, x, y, z, yaw, pitch).toByteBuf();
    }

    public static ByteBuf gameEvent(int typeId, float param) {
        return new ClientBoundGameEventPacket(typeId, param).toByteBuf();
    }

    public static ByteBuf initializeBorder(double centerX, double centerZ, double oldSize, double newSize, long lerpTime,
                                           int absoluteMaxSize, int warningBlocks, int warningTime) {
        return new ClientBoundInitializeBorderPacket(centerX, centerZ, oldSize, newSize, lerpTime, absoluteMaxSize, warningBlocks, warningTime).toByteBuf();
    }

    public static ByteBuf setChunkCacheCenter(int chunkX, int chunkZ) {
        return new ClientBoundSetChunkCacheCenterPacket(chunkX, chunkZ).toByteBuf();
    }

    public static ByteBuf setChunkCacheRadius(int radius) {
        return new ClientBoundSetChunkCacheRadiusPacket(radius).toByteBuf();
    }

    public static ByteBuf setSimulationDistance(int simulationDistance) {
        return new ClientBoundSetSimulationDistancePacket(simulationDistance).toByteBuf();
    }

    public static ByteBuf setTime(long gameTime, long dayTime, boolean tickDayTime) {
        return new ClientBoundSetTimePacket(gameTime, dayTime, tickDayTime).toByteBuf();
    }

    public static ByteBuf emptyLevelChunkWithLight(int chunkX, int chunkZ) {
        return new ClientBoundEmptyLevelChunkWithLightPacket(chunkX, chunkZ).toByteBuf();
    }
}
