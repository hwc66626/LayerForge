package com.layerforge.layerspace.block;

import com.layerforge.layerspace.block.DimensionalConveyorBlock;
import com.layerforge.layerspace.data.LayerDimensionManager;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.data.SharedRegion;
import com.layerforge.layerspace.registry.ModBlockEntities;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DimensionalConveyorBlockEntity
extends BlockEntity {
    private static final double PUSH_SPEED = 0.12;
    private static final int SYNC_INTERVAL = 5;
    private static final double DETECTION_HEIGHT = 1.5;
    private static final String TRANSFER_FLAG = "LayerForgeTransferred";
    private int syncCounter = 0;

    public DimensionalConveyorBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModBlockEntities.DIMENSIONAL_CONVEYOR_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DimensionalConveyorBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (!((Boolean)state.getValue((Property)DimensionalConveyorBlock.ENABLED)).booleanValue()) {
            return;
        }
        Direction facing = (Direction)state.getValue((Property)DimensionalConveyorBlock.FACING);
        long currentTick = serverLevel.getGameTime();
        blockEntity.pushItems(serverLevel, pos, facing);
        ++blockEntity.syncCounter;
        if (blockEntity.syncCounter >= 5) {
            blockEntity.syncCounter = 0;
            blockEntity.syncItemsToOtherLayers(serverLevel, pos, facing, currentTick);
        }
    }

    private void pushItems(ServerLevel level, BlockPos pos, Direction facing) {
        AABB detectionBox = new AABB((double)pos.getX(), (double)pos.getY() + 0.3, (double)pos.getZ(), (double)pos.getX() + 1.0, (double)pos.getY() + 0.3 + 1.5, (double)pos.getZ() + 1.0);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, detectionBox);
        Vec3 pushVec = new Vec3((double)facing.getStepX(), 0.0, (double)facing.getStepZ()).scale(0.12);
        for (ItemEntity item : items) {
            Vec3 vel = item.getDeltaMovement();
            if (vel.lengthSqr() >= 0.0576) continue;
            item.setDeltaMovement(pushVec.x, vel.y, pushVec.z);
        }
    }

    private void syncItemsToOtherLayers(ServerLevel level, BlockPos pos, Direction facing, long currentTick) {
        MinecraftServer server = level.getServer();
        LayerSpaceManager manager = LayerSpaceManager.get(server.overworld());
        LayerSpace space = manager.getActiveSpace();
        if (space == null) {
            return;
        }
        int sourceLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(server, level);
        if (sourceLayerIndex < 0) {
            return;
        }
        if (!space.isInSharedRegion(pos, sourceLayerIndex)) {
            return;
        }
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
        AABB detectionBox = new AABB((double)pos.getX(), (double)pos.getY() + 0.3, (double)pos.getZ(), (double)pos.getX() + 1.0, (double)pos.getY() + 0.3 + 1.5, (double)pos.getZ() + 1.0);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, detectionBox);
        for (ItemEntity sourceItem : items) {
            if (sourceItem.getAge() < 10 || sourceItem.getPersistentData().getBoolean(TRANSFER_FLAG) || !space.isInSharedRegion(sourceItem.blockPosition(), sourceLayerIndex)) continue;
            ItemStack stack = sourceItem.getItem().copy();
            Vec3 position = sourceItem.position();
            Vec3 velocity = sourceItem.getDeltaMovement();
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
            }
            sourceItem.discard();
        }
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
    }

    public void load(CompoundTag tag) {
        super.load(tag);
    }
}
