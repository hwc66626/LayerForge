/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraftforge.common.world.ForgeChunkManager
 */
package com.layerforge.layerspace.data;

import com.layerforge.layerspace.LayerForgeMod;
import com.layerforge.layerspace.data.LayerDimensionManager;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.data.SharedRegion;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;

public class ChunkLoadManager {
    private static final Map<UUID, Map<Integer, Set<Long>>> regionChunkTickets = new HashMap<UUID, Map<Integer, Set<Long>>>();

    public static void forceLoadSharedRegion(MinecraftServer server, SharedRegion region, LayerSpace space) {
        if (region == null || !region.isEnabled()) {
            return;
        }
        Set<Long> chunkPositions = ChunkLoadManager.getChunkPositionsForRegion(region);
        UUID regionId = region.getId();
        int layerCount = space.getLayers().size();
        Set<Integer> involvedLayers = region.getInvolvedLayers(layerCount);
        HashMap dimTickets = new HashMap();
        BlockPos owner = region.getMin();
        for (int layerIndex : involvedLayers) {
            ServerLevel level = LayerDimensionManager.getLayerDimension(server, layerIndex);
            if (level == null) continue;
            HashSet<Long> loadedChunks = new HashSet<Long>();
            for (long chunkPosLong : chunkPositions) {
                int cz;
                int cx = (int)chunkPosLong;
                boolean success = ForgeChunkManager.forceChunk((ServerLevel)level, (String)"layerforge", (BlockPos)owner, (int)cx, (int)(cz = (int)(chunkPosLong >> 32)), (boolean)true, (boolean)true);
                if (!success) continue;
                loadedChunks.add(chunkPosLong);
            }
            if (loadedChunks.isEmpty()) continue;
            dimTickets.put(layerIndex, loadedChunks);
            LayerForgeMod.LOGGER.debug("\u5171\u4eab\u533a\u57df {} \u5728\u5c42 {} \u5f3a\u5236\u52a0\u8f7d\u4e86 {} \u4e2a\u533a\u5757", (Object)region.getName(), (Object)layerIndex, (Object)loadedChunks.size());
        }
        if (!dimTickets.isEmpty()) {
            regionChunkTickets.put(regionId, dimTickets);
        }
    }

    public static void unforceSharedRegion(MinecraftServer server, SharedRegion region) {
        if (region == null) {
            return;
        }
        UUID regionId = region.getId();
        Map<Integer, Set<Long>> dimTickets = regionChunkTickets.remove(regionId);
        if (dimTickets == null) {
            return;
        }
        BlockPos owner = region.getMin();
        for (Map.Entry<Integer, Set<Long>> entry : dimTickets.entrySet()) {
            int layerIndex = entry.getKey();
            ServerLevel level = LayerDimensionManager.getLayerDimension(server, layerIndex);
            if (level == null) continue;
            Set<Long> chunks = entry.getValue();
            for (long chunkPosLong : chunks) {
                int cx = (int)chunkPosLong;
                int cz = (int)(chunkPosLong >> 32);
                ForgeChunkManager.forceChunk((ServerLevel)level, (String)"layerforge", (BlockPos)owner, (int)cx, (int)cz, (boolean)false, (boolean)true);
            }
            LayerForgeMod.LOGGER.debug("\u5171\u4eab\u533a\u57df {} \u5728\u5c42 {} \u53d6\u6d88\u5f3a\u5236\u52a0\u8f7d {} \u4e2a\u533a\u5757", (Object)region.getName(), (Object)layerIndex, (Object)chunks.size());
        }
    }

    public static void onLayerAdded(MinecraftServer server, LayerSpace space, int newLayerIndex) {
        ServerLevel level = LayerDimensionManager.getLayerDimension(server, newLayerIndex);
        if (level == null) {
            return;
        }
        for (SharedRegion region : space.getSharedRegions().values()) {
            if (!region.isEnabled() || !region.isLayerInvolved(newLayerIndex)) continue;
            Set<Long> chunkPositions = ChunkLoadManager.getChunkPositionsForRegion(region);
            BlockPos owner = region.getMin();
            HashSet<Long> loadedChunks = new HashSet<Long>();
            for (long chunkPosLong : chunkPositions) {
                int cz;
                int cx = (int)chunkPosLong;
                if (!ForgeChunkManager.forceChunk((ServerLevel)level, (String)"layerforge", (BlockPos)owner, (int)cx, (int)(cz = (int)(chunkPosLong >> 32)), (boolean)true, (boolean)true)) continue;
                loadedChunks.add(chunkPosLong);
            }
            if (loadedChunks.isEmpty()) continue;
            regionChunkTickets.computeIfAbsent(region.getId(), k -> new HashMap()).put(newLayerIndex, loadedChunks);
        }
    }

    public static Set<Long> getChunkPositionsForRegion(SharedRegion region) {
        HashSet<Long> chunks = new HashSet<Long>();
        BlockPos min = region.getMin();
        BlockPos max = region.getMax();
        int minChunkX = min.getX() >> 4;
        int maxChunkX = max.getX() >> 4;
        int minChunkZ = min.getZ() >> 4;
        int maxChunkZ = max.getZ() >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
            for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                chunks.add(ChunkPos.asLong((int)cx, (int)cz));
            }
        }
        return chunks;
    }

    public static void restoreAllChunkLoads(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        LayerSpaceManager manager = LayerSpaceManager.get(overworld);
        LayerSpace space = manager.getActiveSpace();
        if (space == null) {
            return;
        }
        for (SharedRegion region : space.getSharedRegions().values()) {
            if (!region.isEnabled()) continue;
            ChunkLoadManager.forceLoadSharedRegion(server, region, space);
        }
        LayerForgeMod.LOGGER.info("\u5df2\u6062\u590d {} \u4e2a\u5171\u4eab\u533a\u57df\u7684\u533a\u5757\u5e38\u52a0\u8f7d", (Object)space.getSharedRegions().size());
    }
}

