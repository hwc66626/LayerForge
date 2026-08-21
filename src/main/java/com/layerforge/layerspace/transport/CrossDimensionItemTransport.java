/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.layerforge.layerspace.transport;

import com.layerforge.layerspace.LayerForgeMod;
import com.layerforge.layerspace.data.LayerDimensionManager;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.data.SharedRegion;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CrossDimensionItemTransport {
    private static final int CHECK_INTERVAL = 10;
    private static final int TRANSFER_COOLDOWN = 40;
    private static final double MIN_VELOCITY = 0.02;
    private static final int MIN_AGE = 20;
    private static final String TRANSFER_FLAG = "LayerForgeTransferred";
    private static final ConcurrentHashMap<String, Long> recentTransfers = new ConcurrentHashMap();
    private static int tickCounter = 0;

    public static void onServerTick(MinecraftServer server) {
        if (++tickCounter < 10) {
            return;
        }
        tickCounter = 0;
        long currentTick = server.getTickCount();
        CrossDimensionItemTransport.cleanupExpiredRecords(currentTick);
        LayerSpaceManager manager = LayerSpaceManager.get(server.overworld());
        LayerSpace space = manager.getActiveSpace();
        if (space == null || space.getSharedRegions().isEmpty()) {
            return;
        }
        int totalLayers = space.getLayers().size();
        for (int layerIndex = 0; layerIndex < totalLayers; ++layerIndex) {
            ServerLevel level = LayerDimensionManager.getLayerDimension(server, layerIndex);
            if (level == null) continue;
            ArrayList<ItemEntity> itemsToTransfer = new ArrayList<ItemEntity>();
            for (Entity entity : level.getAllEntities()) {
                String posKey;
                Long expiry;
                Vec3 velocity;
                BlockPos pos;
                ItemEntity itemEntity;
                if (!(entity instanceof ItemEntity)) continue;
                itemEntity = (ItemEntity)entity;
                pos = entity.blockPosition();
                boolean inRegion = space.isInSharedRegion(pos, layerIndex);
                if (entity.getPersistentData().getBoolean(TRANSFER_FLAG)) {
                    if (!inRegion) {
                        entity.getPersistentData().putBoolean(TRANSFER_FLAG, false);
                    }
                    continue;
                }
                if (!inRegion || itemEntity.getAge() < 20 || (velocity = entity.getDeltaMovement()).lengthSqr() < 4.0E-4 || (expiry = recentTransfers.get(posKey = String.valueOf(level.dimension().location()) + ":" + pos.asLong())) != null && expiry >= currentTick || itemEntity.hasPickUpDelay()) continue;
                itemsToTransfer.add(itemEntity);
            }
            for (ItemEntity itemEntity : itemsToTransfer) {
                CrossDimensionItemTransport.transferItemToOtherLayers(server, space, itemEntity, layerIndex, currentTick);
            }
        }
    }

    private static void transferItemToOtherLayers(MinecraftServer server, LayerSpace space, ItemEntity sourceEntity, int sourceLayerIndex, long currentTick) {
        BlockPos pos = sourceEntity.blockPosition();
        ItemStack stack = sourceEntity.getItem().copy();
        List<SharedRegion> regions = space.getSharedRegionsContaining(pos, sourceLayerIndex);
        if (regions.isEmpty()) {
            return;
        }
        HashSet<Integer> targetLayers = new HashSet<Integer>();
        int totalLayers = space.getLayers().size();
        for (SharedRegion region : regions) {
            targetLayers.addAll(region.getSyncTargets(sourceLayerIndex, totalLayers));
        }
        if (targetLayers.isEmpty()) {
            return;
        }
        String sourcePosKey = String.valueOf(sourceEntity.level().dimension().location()) + ":" + pos.asLong();
        recentTransfers.put(sourcePosKey, currentTick + 40L);
        Vec3 velocity = sourceEntity.getDeltaMovement();
        Vec3 position = sourceEntity.position();
        Iterator iterator = targetLayers.iterator();
        while (iterator.hasNext()) {
            int targetLayerIndex = (Integer)iterator.next();
            ServerLevel targetLevel = LayerDimensionManager.getLayerDimension(server, targetLayerIndex);
            if (targetLevel == null) continue;
            ItemEntity newEntity = new ItemEntity((Level)targetLevel, position.x, position.y, position.z, stack.copy());
            newEntity.setDeltaMovement(velocity.x, velocity.y, velocity.z);
            newEntity.setPickUpDelay(20);
            newEntity.getPersistentData().putBoolean(TRANSFER_FLAG, true);
            targetLevel.addFreshEntity((Entity)newEntity);
            String targetPosKey = String.valueOf(targetLevel.dimension().location()) + ":" + BlockPos.containing((Position)position).asLong();
            recentTransfers.put(targetPosKey, currentTick + 40L);
        }
        sourceEntity.discard();
        LayerForgeMod.LOGGER.debug("\u8de8\u7ef4\u5ea6\u4f20\u9001\u7269\u54c1: {} \u4ece\u5c42 {} \u4f20\u9001\u5230 {} \u4e2a\u76ee\u6807\u5c42", (Object)stack.getHoverName().getString(), (Object)sourceLayerIndex, (Object)targetLayers.size());
    }

    private static void cleanupExpiredRecords(long currentTick) {
        recentTransfers.entrySet().removeIf(entry -> (Long)entry.getValue() < currentTick);
    }
}

