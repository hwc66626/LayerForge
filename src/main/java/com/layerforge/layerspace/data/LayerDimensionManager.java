/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.layerforge.layerspace.data;

import com.layerforge.layerspace.LayerForgeMod;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.data.SharedRegion;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LayerDimensionManager {
    public static final int MAX_VOID_DIMENSIONS = 16;
    private static final String DIM_PREFIX = "layer_dim_";
    private static final Set<String> syncingPositions = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Integer> playerLayerDim = new HashMap<UUID, Integer>();
    private static final ConcurrentHashMap<String, Long> recentlySynced = new ConcurrentHashMap();
    private static final long SYNC_WINDOW = 6L;

    public static boolean wasRecentlySynced(ServerLevel level, BlockPos pos, long currentTick) {
        String key = String.valueOf(level.dimension().location()) + ":" + pos.asLong();
        Long expiry = recentlySynced.get(key);
        if (expiry == null) {
            return false;
        }
        if (expiry < currentTick) {
            recentlySynced.remove(key);
            return false;
        }
        return true;
    }

    private static void markAsSynced(ServerLevel level, BlockPos pos, long currentTick) {
        String key = String.valueOf(level.dimension().location()) + ":" + pos.asLong();
        recentlySynced.put(key, currentTick + 2L);
    }

    public static void cleanupExpiredSyncs(long currentTick) {
        recentlySynced.entrySet().removeIf(entry -> (Long)entry.getValue() < currentTick);
    }

    private static boolean isUnbreakable(BlockState state) {
        return state.getBlock() == Blocks.BEDROCK || state.getDestroySpeed(null, null) < 0.0f;
    }

    private static void updateSurroundingBlocks(ServerLevel targetLevel, BlockPos pos, BlockState sourceState) {
        targetLevel.updateNeighborsAt(pos, sourceState.getBlock());
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = targetLevel.getBlockState(neighborPos);
            if (neighborState.isAir()) continue;
            neighborState.updateIndirectNeighbourShapes((LevelAccessor)targetLevel, neighborPos, 3);
        }
    }

    public static ResourceKey<Level> getDimensionKey(int index) {
        if (index < 0 || index >= 16) {
            throw new IllegalArgumentException("Invalid dimension index: " + index);
        }
        return ResourceKey.create((ResourceKey)Registries.DIMENSION, (ResourceLocation)new ResourceLocation("layerforge", DIM_PREFIX + index));
    }

    public static ServerLevel getLayerDimension(MinecraftServer server, int layerIndex) {
        if (layerIndex == 0) {
            return server.overworld();
        }
        ResourceKey<Level> dimKey = LayerDimensionManager.getDimensionKey(layerIndex - 1);
        return server.getLevel(dimKey);
    }

    public static int getLayerIndexFromLevel(MinecraftServer server, ServerLevel level) {
        if (level.equals(server.overworld())) {
            return 0;
        }
        for (int i = 0; i < 16; ++i) {
            ResourceKey<Level> dimKey = LayerDimensionManager.getDimensionKey(i);
            ServerLevel dimLevel = server.getLevel(dimKey);
            if (dimLevel == null || !dimLevel.equals(level)) continue;
            return i + 1;
        }
        return -1;
    }

    public static boolean isLayerDimension(MinecraftServer server, ServerLevel level) {
        return LayerDimensionManager.getLayerIndexFromLevel(server, level) >= 0;
    }

    public static boolean teleportPlayerToLayer(ServerPlayer player, int layerIndex) {
        MinecraftServer server = player.server;
        ServerLevel targetLevel = LayerDimensionManager.getLayerDimension(server, layerIndex);
        if (targetLevel == null) {
            LayerForgeMod.LOGGER.error("\u65e0\u6cd5\u627e\u5230\u5c42 {} \u5bf9\u5e94\u7684\u7ef4\u5ea6", (Object)layerIndex);
            return false;
        }
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        if (player.level().dimension().equals((Object)targetLevel.dimension())) {
            playerLayerDim.put(player.getUUID(), layerIndex);
            return true;
        }
        BlockPos targetPos = BlockPos.containing((double)x, (double)y, (double)z);
        if (targetPos.getY() < targetLevel.getMinBuildHeight()) {
            y = targetLevel.getMinBuildHeight() + 1;
        }
        if (layerIndex > 0) {
            LayerDimensionManager.ensureSharedBlocksSynced(server, targetLevel, layerIndex);
        }
        player.teleportTo(targetLevel, x, y, z, player.getYRot(), player.getXRot());
        playerLayerDim.put(player.getUUID(), layerIndex);
        LayerForgeMod.LOGGER.debug("\u73a9\u5bb6 {} \u4f20\u9001\u5230\u5c42 {} (\u7ef4\u5ea6: {})", (Object)player.getDisplayName().getString(), (Object)layerIndex, (Object)targetLevel.dimension().location());
        return true;
    }

    public static void ensureSharedBlocksSynced(MinecraftServer server, ServerLevel targetLevel, int layerIndex) {
        LayerSpaceManager manager = LayerSpaceManager.get(server.overworld());
        LayerSpace space = manager.getActiveSpace();
        if (space == null || space.getSharedRegions().isEmpty()) {
            return;
        }
        long currentTick = server.getTickCount();
        for (SharedRegion region : space.getSharedRegions().values()) {
            ServerLevel sourceLevel;
            if (!region.isEnabled() || !region.isLayerInvolved(layerIndex) || (sourceLevel = LayerDimensionManager.getLayerDimension(server, region.getSourceLayer())) == null || sourceLevel.equals(targetLevel)) continue;
            for (long posLong : region.getSharedBlocks()) {
                BlockPos pos = BlockPos.of((long)posLong);
                BlockState sourceState = sourceLevel.getBlockState(pos);
                BlockState targetState = targetLevel.getBlockState(pos);
                if (targetState.equals(sourceState) || LayerDimensionManager.isUnbreakable(targetState)) continue;
                LayerDimensionManager.markAsSynced(targetLevel, pos, currentTick);
                targetLevel.setBlock(pos, sourceState, 3);
                LayerDimensionManager.updateSurroundingBlocks(targetLevel, pos, sourceState);
                BlockEntity sourceBE = sourceLevel.getBlockEntity(pos);
                if (sourceBE == null) continue;
                CompoundTag tag = sourceBE.saveWithFullMetadata();
                BlockEntity targetBE = targetLevel.getBlockEntity(pos);
                if (targetBE == null) continue;
                targetBE.load(tag);
                targetBE.setChanged();
            }
        }
    }

    public static int getPlayerLayerIndex(UUID playerId) {
        Integer layerIdx = playerLayerDim.get(playerId);
        return layerIdx == null ? 0 : layerIdx;
    }

    public static void cleanupPlayer(UUID playerId) {
        playerLayerDim.remove(playerId);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void syncSharedBlock(ServerLevel sourceLevel, BlockPos pos, LayerSpace space) {
        MinecraftServer server = sourceLevel.getServer();
        int sourceLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(server, sourceLevel);
        List<SharedRegion> involvedRegions = space.getSharedRegionsContaining(pos, sourceLayerIndex);
        if (involvedRegions.isEmpty()) {
            return;
        }
        HashSet<Integer> syncTargetLayers = new HashSet<Integer>();
        int totalLayers = space.getLayers().size();
        for (SharedRegion region : involvedRegions) {
            syncTargetLayers.addAll(region.getSyncTargets(sourceLayerIndex, totalLayers));
        }
        if (syncTargetLayers.isEmpty()) {
            return;
        }
        String syncKey = "sync:" + String.valueOf(sourceLevel.dimension().location()) + ":" + pos.asLong();
        if (!syncingPositions.add(syncKey)) {
            return;
        }
        try {
            long currentTick = server.getTickCount();
            BlockState sourceState = sourceLevel.getBlockState(pos);
            CompoundTag sourceBEtag = null;
            BlockEntity sourceBE = sourceLevel.getBlockEntity(pos);
            if (sourceBE != null) {
                sourceBEtag = sourceBE.saveWithFullMetadata();
            }
            Iterator iterator = syncTargetLayers.iterator();
            while (iterator.hasNext()) {
                String targetSyncKey;
                int targetLayerIndex = (Integer)iterator.next();
                ServerLevel targetLevel = LayerDimensionManager.getLayerDimension(server, targetLayerIndex);
                if (targetLevel == null || targetLevel.equals(sourceLevel) || syncingPositions.contains(targetSyncKey = "sync:" + String.valueOf(targetLevel.dimension().location()) + ":" + pos.asLong())) continue;
                syncingPositions.add(targetSyncKey);
                try {
                    BlockEntity targetBE;
                    BlockState targetState = targetLevel.getBlockState(pos);
                    if (targetState.equals(sourceState) || LayerDimensionManager.isUnbreakable(targetState) && !LayerDimensionManager.isUnbreakable(sourceState)) continue;
                    LayerDimensionManager.markAsSynced(targetLevel, pos, currentTick);
                    targetLevel.setBlock(pos, sourceState, 3);
                    LayerDimensionManager.updateSurroundingBlocks(targetLevel, pos, sourceState);
                    if (sourceBEtag == null || (targetBE = targetLevel.getBlockEntity(pos)) == null) continue;
                    targetBE.load(sourceBEtag);
                    targetBE.setChanged();
                }
                finally {
                    syncingPositions.remove(targetSyncKey);
                }
            }
        }
        finally {
            syncingPositions.remove(syncKey);
        }
    }
}

