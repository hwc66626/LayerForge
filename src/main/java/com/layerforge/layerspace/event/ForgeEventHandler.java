/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.TickTask
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.piston.PistonBaseBlock
 *  net.minecraft.world.level.block.piston.PistonStructureResolver
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.event.level.BlockEvent$NeighborNotifyEvent
 *  net.minecraftforge.event.level.PistonEvent$Post
 *  net.minecraftforge.event.server.ServerStartedEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.network.PacketDistributor
 */
package com.layerforge.layerspace.event;

import com.layerforge.layerspace.data.ChunkLoadManager;
import com.layerforge.layerspace.data.Layer;
import com.layerforge.layerspace.data.LayerDimensionManager;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.flight.FlightManager;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.SyncLayerDataPacket;
import com.layerforge.layerspace.transport.CrossDimensionItemTransport;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid="layerforge", bus=Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEventHandler {
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        server.tell(new TickTask(server.getTickCount() + 5, () -> ChunkLoadManager.restoreAllChunkLoads(server)));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        CrossDimensionItemTransport.onServerTick(event.getServer());
        LayerDimensionManager.cleanupExpiredSyncs(event.getServer().getTickCount());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        LayerSpace space;
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        LayerSpaceManager manager = LayerSpaceManager.get(player2.serverLevel());
        int playerLayerIndex = manager.getPlayerLayerIndex(player2.getUUID());
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player2), (Object)new SyncLayerDataPacket(manager.save(new CompoundTag())));
        if (playerLayerIndex > 0 && (space = manager.getActiveSpace()) != null) {
            Layer layer = space.getLayerByIndex(playerLayerIndex);
            if (layer != null) {
                LayerDimensionManager.teleportPlayerToLayer(player2, playerLayerIndex);
                FlightManager.onLayerChanged(player2, layer, false);
            } else {
                manager.setPlayerLayerIndex(player2.getUUID(), 0);
                manager.setDirty();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        FlightManager.cleanupPlayer(player2.getUUID());
        LayerDimensionManager.cleanupPlayer(player2.getUUID());
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        MinecraftServer server;
        long currentTick;
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)levelAccessor;
        LayerSpaceManager manager = LayerSpaceManager.get(serverLevel);
        LayerSpace space = manager.getActiveSpace();
        if (space == null || space.getActiveLayer() == null) {
            return;
        }
        BlockPos pos = event.getPos();
        int currentLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(serverLevel.getServer(), serverLevel);
        if (currentLayerIndex < 0) {
            return;
        }
        if (LayerDimensionManager.wasRecentlySynced(serverLevel, pos, currentTick = (long)(server = serverLevel.getServer()).getTickCount())) {
            return;
        }
        if (space.getActiveLayer().isLocked()) {
            event.setCanceled(true);
            return;
        }
        space.addBlockToAllRegions(pos, currentLayerIndex);
        if (space.isInSharedRegion(pos, currentLayerIndex)) {
            LayerDimensionManager.syncSharedBlock(serverLevel, pos, space);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        MinecraftServer server;
        long currentTick;
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)levelAccessor;
        LayerSpaceManager manager = LayerSpaceManager.get(serverLevel);
        LayerSpace space = manager.getActiveSpace();
        if (space == null || space.getActiveLayer() == null) {
            return;
        }
        BlockPos pos = event.getPos();
        int currentLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(serverLevel.getServer(), serverLevel);
        if (currentLayerIndex < 0) {
            return;
        }
        if (LayerDimensionManager.wasRecentlySynced(serverLevel, pos, currentTick = (long)(server = serverLevel.getServer()).getTickCount())) {
            return;
        }
        if (space.getActiveLayer().isLocked()) {
            event.setCanceled(true);
            return;
        }
        if (space.isInSharedRegion(pos, currentLayerIndex)) {
            server.tell(new TickTask(server.getTickCount() + 1, () -> {
                LayerDimensionManager.syncSharedBlock(serverLevel, pos, space);
                space.removeBlockFromAllRegions(pos);
                space.cleanupEmptyRegions();
                manager.setDirty();
            }));
        }
    }

    @SubscribeEvent
    public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        MinecraftServer server;
        long currentTick;
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)levelAccessor;
        LayerSpaceManager manager = LayerSpaceManager.get(serverLevel);
        LayerSpace space = manager.getActiveSpace();
        if (space == null) {
            return;
        }
        BlockPos pos = event.getPos();
        int currentLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(serverLevel.getServer(), serverLevel);
        if (currentLayerIndex < 0) {
            return;
        }
        if (LayerDimensionManager.wasRecentlySynced(serverLevel, pos, currentTick = (long)(server = serverLevel.getServer()).getTickCount())) {
            return;
        }
        if (space.isInSharedRegion(pos, currentLayerIndex)) {
            server.tell(new TickTask(server.getTickCount() + 1, () -> LayerDimensionManager.syncSharedBlock(serverLevel, pos, space)));
        }
    }

    @SubscribeEvent
    public static void onPistonPost(PistonEvent.Post event) {
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)levelAccessor;
        LayerSpaceManager manager = LayerSpaceManager.get(serverLevel);
        LayerSpace space = manager.getActiveSpace();
        if (space == null) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        long currentTick = server.getTickCount();
        int currentLayerIndex = LayerDimensionManager.getLayerIndexFromLevel(serverLevel.getServer(), serverLevel);
        if (currentLayerIndex < 0) {
            return;
        }
        PistonStructureResolver resolver = event.getStructureHelper();
        if (resolver == null) {
            return;
        }
        Direction direction = event.getDirection();
        BlockState pistonBlockState = serverLevel.getBlockState(event.getPos());
        boolean isExtending = pistonBlockState.hasProperty((Property)PistonBaseBlock.EXTENDED) && (Boolean)pistonBlockState.getValue((Property)PistonBaseBlock.EXTENDED) != false;
        Direction moveDirection = isExtending ? direction : direction.getOpposite();
        HashSet<BlockPos> affectedPositions = new HashSet<BlockPos>();
        affectedPositions.add(event.getPos());
        for (BlockPos movedPos : resolver.getToPush()) {
            affectedPositions.add(movedPos);
            BlockPos newPos = movedPos.relative(moveDirection);
            affectedPositions.add(newPos);
            space.addBlockToAllRegions(newPos, currentLayerIndex);
        }
        for (BlockPos destroyedPos : resolver.getToDestroy()) {
            affectedPositions.add(destroyedPos);
        }
        for (BlockPos pos : affectedPositions) {
            if (LayerDimensionManager.wasRecentlySynced(serverLevel, pos, currentTick) || !space.isInSharedRegion(pos, currentLayerIndex)) continue;
            server.tell(new TickTask(server.getTickCount() + 1, () -> LayerDimensionManager.syncSharedBlock(serverLevel, pos, space)));
        }
    }
}

