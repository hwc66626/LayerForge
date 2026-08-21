/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.PacketDistributor
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.client.UIConstants;
import com.layerforge.layerspace.data.ChunkLoadManager;
import com.layerforge.layerspace.data.GlueGroupData;
import com.layerforge.layerspace.data.Layer;
import com.layerforge.layerspace.data.LayerDimensionManager;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.data.SharedRegion;
import com.layerforge.layerspace.flight.FlightManager;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.OpenWorkflowPacket;
import com.layerforge.layerspace.network.SharedBlockManagementPacket;
import com.layerforge.layerspace.network.SyncLayerDataPacket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class WorkflowActionPacket {
    private final ActionType actionType;
    private final String stringValue;
    private final int intValue;
    private final long pos1Long;
    private final long pos2Long;
    private final UUID uuid1;
    private final UUID uuid2;
    private final int posX;
    private final int posY;

    public WorkflowActionPacket(ActionType actionType, String stringValue, int intValue, long pos1Long, long pos2Long, UUID uuid1, UUID uuid2, int posX, int posY) {
        this.actionType = actionType;
        this.stringValue = stringValue;
        this.intValue = intValue;
        this.pos1Long = pos1Long;
        this.pos2Long = pos2Long;
        this.uuid1 = uuid1;
        this.uuid2 = uuid2;
        this.posX = posX;
        this.posY = posY;
    }

    public static void encode(WorkflowActionPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum((Enum)msg.actionType);
        buf.writeUtf(msg.stringValue != null ? msg.stringValue : "");
        buf.writeInt(msg.intValue);
        buf.writeLong(msg.pos1Long);
        buf.writeLong(msg.pos2Long);
        buf.writeBoolean(msg.uuid1 != null);
        if (msg.uuid1 != null) {
            buf.writeUUID(msg.uuid1);
        }
        buf.writeBoolean(msg.uuid2 != null);
        if (msg.uuid2 != null) {
            buf.writeUUID(msg.uuid2);
        }
        buf.writeInt(msg.posX);
        buf.writeInt(msg.posY);
    }

    public static WorkflowActionPacket decode(FriendlyByteBuf buf) {
        ActionType actionType = (ActionType)buf.readEnum(ActionType.class);
        String stringValue = buf.readUtf();
        int intValue = buf.readInt();
        long pos1Long = buf.readLong();
        long pos2Long = buf.readLong();
        UUID uuid1 = buf.readBoolean() ? buf.readUUID() : null;
        UUID uuid2 = buf.readBoolean() ? buf.readUUID() : null;
        int posX = buf.readInt();
        int posY = buf.readInt();
        return new WorkflowActionPacket(actionType, stringValue, intValue, pos1Long, pos2Long, uuid1, uuid2, posX, posY);
    }

    public static void handle(WorkflowActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ((NetworkEvent.Context)ctx.get()).getSender();
            if (player == null) {
                return;
            }
            LayerSpaceManager manager = LayerSpaceManager.get(player.serverLevel());
            switch (msg.actionType) {
                case OPEN_WORKFLOW: {
                    NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new OpenWorkflowPacket(manager));
                    break;
                }
                case SET_POS1: {
                    manager.setPlayerPos1(player.getUUID(), BlockPos.of((long)msg.pos1Long));
                    manager.setDirty();
                    break;
                }
                case SET_POS2: {
                    manager.setPlayerPos2(player.getUUID(), BlockPos.of((long)msg.pos2Long));
                    manager.setDirty();
                    break;
                }
                case CREATE_SHARED_REGION_FROM_SELECTION: {
                    String name;
                    SharedRegion newRegion;
                    BlockPos pos1 = manager.getPlayerPos1(player.getUUID());
                    BlockPos pos2 = manager.getPlayerPos2(player.getUUID());
                    if (pos1 == null || pos2 == null) break;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null) {
                        space = manager.createSpace("\u9ed8\u8ba4\u7a7a\u95f4");
                    }
                    if ((newRegion = space.addSharedRegion(name = msg.stringValue.isEmpty() ? "\u5171\u4eab\u533a\u57df" : msg.stringValue, pos1, pos2)) != null) {
                        ChunkLoadManager.forceLoadSharedRegion(player.server, newRegion, space);
                    }
                    manager.clearPlayerSelection(player.getUUID());
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CLEAR_SELECTION: {
                    manager.clearPlayerSelection(player.getUUID());
                    manager.setDirty();
                    break;
                }
                case GLUE_ADD_BLOCK: {
                    GlueGroupData group;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || space.getActiveLayer() == null) break;
                    Layer layer = space.getActiveLayer();
                    BlockPos pos = BlockPos.of((long)msg.pos1Long);
                    UUID groupId = manager.getPlayerGlueGroup(player.getUUID());
                    if (groupId == null || !layer.getGlueGroups().containsKey(groupId)) {
                        group = new GlueGroupData(layer.getId());
                        layer.addGlueGroup(group);
                        groupId = group.getId();
                        manager.setPlayerGlueGroup(player.getUUID(), groupId);
                    }
                    if ((group = layer.getGlueGroups().get(groupId)) != null && !group.contains(pos)) {
                        group.addBlock(pos);
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u65b9\u5757\u5df2\u6dfb\u52a0\u5230\u80f6\u6c34\u7ec4: ")).append((Component)Component.literal((String)("[" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]"))).append((Component)Component.literal((String)("\u00a77 (\u7ec4\u5185: " + group.size() + "\u65b9\u5757)"))));
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case GLUE_REMOVE_BLOCK: {
                    GlueGroupData group;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || space.getActiveLayer() == null) break;
                    Layer layer = space.getActiveLayer();
                    BlockPos pos = BlockPos.of((long)msg.pos1Long);
                    UUID groupId = manager.getPlayerGlueGroup(player.getUUID());
                    if (groupId != null && (group = layer.getGlueGroups().get(groupId)) != null && group.contains(pos)) {
                        group.removeBlock(pos);
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7c", "\u65b9\u5757\u5df2\u4ece\u80f6\u6c34\u7ec4\u79fb\u9664")));
                        if (group.size() == 0) {
                            layer.removeGlueGroup(groupId);
                            manager.setPlayerGlueGroup(player.getUUID(), null);
                            player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a77", "\u80f6\u6c34\u7ec4\u5df2\u7a7a\uff0c\u81ea\u52a8\u5220\u9664")));
                        }
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case GLUE_FINISH_GROUP: {
                    UUID groupId;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || space.getActiveLayer() == null || (groupId = manager.getPlayerGlueGroup(player.getUUID())) == null) break;
                    GlueGroupData group = space.getActiveLayer().getGlueGroups().get(groupId);
                    if (group != null) {
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u80f6\u6c34\u7ec4\u5df2\u5b8c\u6210\uff0c\u5305\u542b ")).append((Component)Component.literal((String)(group.size() + " \u4e2a\u65b9\u5757"))));
                    }
                    manager.setPlayerGlueGroup(player.getUUID(), null);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CYCLE_LAYER_NEXT: 
                case CYCLE_LAYER_PREV: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || space.getLayers().size() <= 1) break;
                    ArrayList<UUID> layerIds = new ArrayList<UUID>(space.getLayers().keySet());
                    int currentIdx = 0;
                    UUID activeId = space.getActiveLayerId();
                    for (int i = 0; i < layerIds.size(); ++i) {
                        if (!layerIds.get(i).equals(activeId)) continue;
                        currentIdx = i;
                        break;
                    }
                    int newIdx = msg.actionType == ActionType.CYCLE_LAYER_NEXT ? (currentIdx + 1) % layerIds.size() : (currentIdx - 1 + layerIds.size()) % layerIds.size();
                    space.setActiveLayer(layerIds.get(newIdx));
                    Layer newLayer = space.getActiveLayer();
                    boolean teleported = LayerDimensionManager.teleportPlayerToLayer(player, newIdx);
                    manager.setPlayerLayerIndex(player.getUUID(), newIdx);
                    boolean isBaseLayer = newIdx == 0;
                    FlightManager.onLayerChanged(player, newLayer, isBaseLayer);
                    String flightHint = isBaseLayer ? "" : "\u00a77 (\u98de\u884c\u5df2\u542f\u7528)";
                    String dimHint = teleported ? "" : "\u00a76 (\u7ef4\u5ea6\u4f20\u9001\u5931\u8d25)";
                    player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u5207\u6362\u5230\u5c42: ")).append((Component)Component.literal((String)newLayer.getName())).append((Component)Component.literal((String)flightHint)).append((Component)Component.literal((String)dimHint)));
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CREATE_SPACE: {
                    manager.createSpace(msg.stringValue.isEmpty() ? "\u65b0\u7a7a\u95f4" : msg.stringValue);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CREATE_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null) break;
                    int color = msg.intValue != 0 ? msg.intValue : -11483016;
                    Layer newLayer = space.addLayer(msg.stringValue.isEmpty() ? "\u65b0\u5c42" : msg.stringValue, color);
                    if (newLayer != null) {
                        int newLayerIndex = space.getLayerIndex(newLayer.getId());
                        ChunkLoadManager.onLayerAdded(player.server, space, newLayerIndex);
                        manager.setDirty();
                        WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                        break;
                    }
                    player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7c", "\u5df2\u8fbe\u5230\u6700\u5927\u5c42\u6570\u9650\u5236")));
                    break;
                }
                case DELETE_SPACE: {
                    if (msg.uuid1 == null) break;
                    manager.removeSpace(msg.uuid1);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case DELETE_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    space.removeLayer(msg.uuid1);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case DELETE_SHARED_REGION: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    SharedRegion region = space.getSharedRegions().get(msg.uuid1);
                    if (region != null) {
                        ChunkLoadManager.unforceSharedRegion(player.server, region);
                    }
                    space.removeSharedRegion(msg.uuid1);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case SET_ACTIVE_SPACE: {
                    if (msg.uuid1 == null) break;
                    manager.setActiveSpace(msg.uuid1);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case SET_ACTIVE_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    space.setActiveLayer(msg.uuid1);
                    Layer newLayer = space.getActiveLayer();
                    int layerIdx = space.getLayerIndex(msg.uuid1);
                    if (layerIdx >= 0) {
                        LayerDimensionManager.teleportPlayerToLayer(player, layerIdx);
                        manager.setPlayerLayerIndex(player.getUUID(), layerIdx);
                    }
                    boolean isBaseLayer = layerIdx == 0;
                    FlightManager.onLayerChanged(player, newLayer, isBaseLayer);
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CREATE_SHARED_REGION: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.pos1Long == 0L || msg.pos2Long == 0L) break;
                    String name = msg.stringValue.isEmpty() ? "\u5171\u4eab\u533a\u57df" : msg.stringValue;
                    SharedRegion newRegion = space.addSharedRegion(name, BlockPos.of((long)msg.pos1Long), BlockPos.of((long)msg.pos2Long));
                    if (newRegion != null) {
                        ChunkLoadManager.forceLoadSharedRegion(player.server, newRegion, space);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CREATE_SHARED_REGION_LAYERED: {
                    SharedRegion newRegion;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.pos1Long == 0L || msg.pos2Long == 0L) break;
                    String name = msg.stringValue.isEmpty() ? "\u5c42\u95f4\u5171\u4eab\u533a\u57df" : msg.stringValue;
                    int sourceLayer = msg.intValue;
                    int targetLayer = msg.posX;
                    HashSet<Integer> targetLayerSet = new HashSet<Integer>();
                    if (targetLayer >= 0) {
                        targetLayerSet.add(targetLayer);
                    }
                    if ((newRegion = space.addSharedRegion(name, BlockPos.of((long)msg.pos1Long), BlockPos.of((long)msg.pos2Long), sourceLayer, targetLayerSet)) != null) {
                        ChunkLoadManager.forceLoadSharedRegion(player.server, newRegion, space);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CONFIGURE_REGION_LAYERS: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    SharedRegion region = space.getSharedRegions().get(msg.uuid1);
                    if (region != null) {
                        ChunkLoadManager.unforceSharedRegion(player.server, region);
                        region.setSourceLayer(msg.intValue);
                        HashSet<Integer> targetLayerSet = new HashSet<Integer>();
                        if (!msg.stringValue.isEmpty()) {
                            String[] parts;
                            for (String part : parts = msg.stringValue.split(",")) {
                                try {
                                    targetLayerSet.add(Integer.parseInt(part.trim()));
                                }
                                catch (NumberFormatException numberFormatException) {
                                    // empty catch block
                                }
                            }
                        }
                        region.setTargetLayers(targetLayerSet);
                        ChunkLoadManager.forceLoadSharedRegion(player.server, region, space);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case CYCLE_REGION_SOURCE_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    SharedRegion region = space.getSharedRegions().get(msg.uuid1);
                    if (region != null) {
                        int totalLayers = space.getLayers().size();
                        int newSource = (region.getSourceLayer() + 1) % totalLayers;
                        ChunkLoadManager.unforceSharedRegion(player.server, region);
                        region.setSourceLayer(newSource);
                        ChunkLoadManager.forceLoadSharedRegion(player.server, region, space);
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u6e90\u5c42\u5df2\u5207\u6362\u4e3a: " + newSource)));
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case TOGGLE_REGION_TARGET_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    SharedRegion region = space.getSharedRegions().get(msg.uuid1);
                    if (region != null) {
                        int toggleLayer = msg.intValue;
                        HashSet<Integer> targets = new HashSet<Integer>(region.getTargetLayers());
                        if (targets.contains(toggleLayer)) {
                            targets.remove(toggleLayer);
                        } else {
                            targets.add(toggleLayer);
                        }
                        ChunkLoadManager.unforceSharedRegion(player.server, region);
                        region.setTargetLayers(targets);
                        ChunkLoadManager.forceLoadSharedRegion(player.server, region, space);
                        boolean nowOn = targets.contains(toggleLayer);
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage(nowOn ? "\u00a7a" : "\u00a7c", "\u5c42 " + toggleLayer + " \u76ee\u6807\u5171\u4eab: " + (nowOn ? "ON" : "OFF"))));
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case RENAME_SPACE: {
                    if (msg.uuid1 == null) break;
                    LayerSpace space = manager.getSpace(msg.uuid1);
                    if (space != null) {
                        space.setName(msg.stringValue);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case RENAME_LAYER: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    Layer layer = space.getLayers().get(msg.uuid1);
                    if (layer != null) {
                        layer.setName(msg.stringValue);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case TOGGLE_FLIGHT: {
                    FlightManager.toggleFlight(player);
                    boolean isFlying = player.getAbilities().flying;
                    player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage(isFlying ? "\u00a7a" : "\u00a7c", isFlying ? "\u98de\u884c\u5df2\u542f\u7528" : "\u98de\u884c\u5df2\u5173\u95ed")));
                    break;
                }
                case TOGGLE_LAYER_LOCK: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || space.getActiveLayer() == null) break;
                    Layer activeLayer = space.getActiveLayer();
                    boolean newLockState = !activeLayer.isLocked();
                    activeLayer.setLocked(newLockState);
                    player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage(newLockState ? "\u00a76" : "\u00a7a", newLockState ? "\u5c42\u5df2\u9501\u5b9a: " + activeLayer.getName() + " (\u7f16\u8f91\u5df2\u7981\u7528)" : "\u5c42\u5df2\u89e3\u9501: " + activeLayer.getName())));
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case LOCK_LAYER_BATCH: 
                case UNLOCK_LAYER_BATCH: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    Layer layer = space.getLayers().get(msg.uuid1);
                    if (layer != null) {
                        boolean lock = msg.actionType == ActionType.LOCK_LAYER_BATCH;
                        layer.setLocked(lock);
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case ENABLE_REGION_BATCH: 
                case DISABLE_REGION_BATCH: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null) break;
                    SharedRegion region = space.getSharedRegions().get(msg.uuid1);
                    if (region != null) {
                        boolean enable = msg.actionType == ActionType.ENABLE_REGION_BATCH;
                        region.setEnabled(enable);
                        if (enable) {
                            ChunkLoadManager.forceLoadSharedRegion(player.server, region, space);
                        } else {
                            ChunkLoadManager.unforceSharedRegion(player.server, region);
                        }
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                    break;
                }
                case OPEN_SHARED_BLOCK_MANAGER: {
                    SharedRegion region;
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null || msg.uuid1 == null || (region = space.getSharedRegions().get(msg.uuid1)) == null) break;
                    int totalLayers = space.getLayers().size();
                    SharedBlockManagementPacket packet = SharedBlockManagementPacket.forRegion(region.getId(), region.getName(), region.getSourceLayer(), region.getTargetLayers(), totalLayers, region.getSharedBlocks(), region.getPos1().asLong(), region.getPos2().asLong());
                    NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)packet);
                    break;
                }
                case REMOVE_SHARED_BLOCK: {
                    LayerSpace space = manager.getActiveSpace();
                    if (space == null) break;
                    BlockPos removePos = BlockPos.of((long)msg.pos1Long);
                    SharedRegion region = null;
                    if (msg.uuid1 != null) {
                        region = space.getSharedRegions().get(msg.uuid1);
                    } else {
                        for (SharedRegion r : space.getSharedRegions().values()) {
                            if (!r.contains(removePos)) continue;
                            region = r;
                            break;
                        }
                    }
                    if (region == null) break;
                    region.removeSharedBlock(removePos);
                    int currentLayerIndex = LayerDimensionManager.getPlayerLayerIndex(player.getUUID());
                    if (region.isLayerInvolved(currentLayerIndex)) {
                        LayerDimensionManager.syncSharedBlock(player.serverLevel(), removePos, space);
                    }
                    if (!region.hasSharedBlocks()) {
                        ChunkLoadManager.unforceSharedRegion(player.server, region);
                        space.removeSharedRegion(region.getId());
                        player.sendSystemMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7e", "\u5171\u4eab\u533a\u57df\u5df2\u65e0\u65b9\u5757\uff0c\u81ea\u52a8\u5220\u9664")));
                    }
                    manager.setDirty();
                    WorkflowActionPacket.sendLayerInfoUpdatePublic(player, manager);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

    private static void syncToPlayer(ServerPlayer player, LayerSpaceManager manager) {
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new SyncLayerDataPacket(manager.save(new CompoundTag())));
    }

    public static void sendLayerInfoUpdatePublic(ServerPlayer player, LayerSpaceManager manager) {
        LayerSpace space = manager.getActiveSpace();
        if (space != null && space.getActiveLayer() != null) {
            Layer layer = space.getActiveLayer();
            ArrayList<UUID> layerIds = new ArrayList<UUID>(space.getLayers().keySet());
            int idx = 0;
            for (int i = 0; i < layerIds.size(); ++i) {
                if (!layerIds.get(i).equals(layer.getId())) continue;
                idx = i;
                break;
            }
            CompoundTag extraData = new CompoundTag();
            extraData.putString("layerName", layer.getName());
            extraData.putInt("layerColor", layer.getColor());
            extraData.putInt("layerIndex", idx);
            extraData.putInt("totalLayers", space.getLayers().size());
            extraData.putBoolean("isBaseLayer", idx == 0);
            extraData.putBoolean("isLocked", layer.isLocked());
            UUID glueId = manager.getPlayerGlueGroup(player.getUUID());
            if (glueId != null && layer.getGlueGroups().containsKey(glueId)) {
                extraData.putInt("glueGroupSize", layer.getGlueGroups().get(glueId).size());
                extraData.putBoolean("hasGlueGroup", true);
            } else {
                extraData.putInt("glueGroupSize", 0);
                extraData.putBoolean("hasGlueGroup", false);
            }
            ListTag regionsTag = new ListTag();
            for (SharedRegion region : space.getSharedRegions().values()) {
                CompoundTag rTag = new CompoundTag();
                rTag.putString("name", region.getName());
                BlockPos min = region.getMin();
                BlockPos max = region.getMax();
                rTag.putInt("minX", min.getX());
                rTag.putInt("minY", min.getY());
                rTag.putInt("minZ", min.getZ());
                rTag.putInt("maxX", max.getX());
                rTag.putInt("maxY", max.getY());
                rTag.putInt("maxZ", max.getZ());
                regionsTag.add(rTag);
            }
            extraData.put("renderRegions", (Tag)regionsTag);
            NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new SyncLayerDataPacket(manager.save(new CompoundTag()), extraData));
        }
    }

    public static enum ActionType {
        OPEN_WORKFLOW,
        CREATE_SPACE,
        CREATE_LAYER,
        DELETE_SPACE,
        DELETE_LAYER,
        DELETE_SHARED_REGION,
        SET_ACTIVE_SPACE,
        SET_ACTIVE_LAYER,
        CREATE_SHARED_REGION,
        CREATE_SHARED_REGION_FROM_SELECTION,
        CREATE_SHARED_REGION_LAYERED,
        CONFIGURE_REGION_LAYERS,
        CYCLE_REGION_SOURCE_LAYER,
        TOGGLE_REGION_TARGET_LAYER,
        RENAME_SPACE,
        RENAME_LAYER,
        SET_POS1,
        SET_POS2,
        CLEAR_SELECTION,
        GLUE_ADD_BLOCK,
        GLUE_REMOVE_BLOCK,
        GLUE_FINISH_GROUP,
        CYCLE_LAYER_NEXT,
        CYCLE_LAYER_PREV,
        TOGGLE_FLIGHT,
        TOGGLE_LAYER_LOCK,
        LOCK_LAYER_BATCH,
        UNLOCK_LAYER_BATCH,
        ENABLE_REGION_BATCH,
        DISABLE_REGION_BATCH,
        OPEN_SHARED_BLOCK_MANAGER,
        REMOVE_SHARED_BLOCK;

    }
}

