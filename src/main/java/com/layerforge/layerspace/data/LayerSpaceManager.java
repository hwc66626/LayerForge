/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.saveddata.SavedData
 */
package com.layerforge.layerspace.data;

import com.layerforge.layerspace.data.LayerSpace;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class LayerSpaceManager
extends SavedData {
    public static final String DATA_NAME = "layerforge_layer_data";
    private final Map<UUID, LayerSpace> spaces = new LinkedHashMap<UUID, LayerSpace>();
    private UUID activeSpaceId;
    private final Map<UUID, BlockPos> playerPos1 = new HashMap<UUID, BlockPos>();
    private final Map<UUID, BlockPos> playerPos2 = new HashMap<UUID, BlockPos>();
    private final Map<UUID, UUID> playerGlueGroup = new HashMap<UUID, UUID>();
    private final Map<UUID, Integer> playerLayerIndex = new HashMap<UUID, Integer>();

    public static LayerSpaceManager get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return (LayerSpaceManager)overworld.getDataStorage().computeIfAbsent(LayerSpaceManager::load, LayerSpaceManager::new, DATA_NAME);
    }

    public static LayerSpaceManager load(CompoundTag tag) {
        CompoundTag entry;
        int i;
        ListTag list;
        LayerSpaceManager manager = new LayerSpaceManager();
        if (tag.hasUUID("activeSpaceId")) {
            manager.activeSpaceId = tag.getUUID("activeSpaceId");
        }
        if (tag.contains("spaces")) {
            list = tag.getList("spaces", 10);
            for (i = 0; i < list.size(); ++i) {
                LayerSpace space = new LayerSpace(list.getCompound(i));
                manager.spaces.put(space.getId(), space);
            }
        }
        if (tag.contains("playerPos1")) {
            list = tag.getList("playerPos1", 10);
            for (i = 0; i < list.size(); ++i) {
                entry = list.getCompound(i);
                manager.playerPos1.put(entry.getUUID("player"), BlockPos.of((long)entry.getLong("pos")));
            }
        }
        if (tag.contains("playerPos2")) {
            list = tag.getList("playerPos2", 10);
            for (i = 0; i < list.size(); ++i) {
                entry = list.getCompound(i);
                manager.playerPos2.put(entry.getUUID("player"), BlockPos.of((long)entry.getLong("pos")));
            }
        }
        if (tag.contains("playerGlueGroup")) {
            list = tag.getList("playerGlueGroup", 10);
            for (i = 0; i < list.size(); ++i) {
                entry = list.getCompound(i);
                manager.playerGlueGroup.put(entry.getUUID("player"), entry.getUUID("groupId"));
            }
        }
        if (tag.contains("playerLayerIndex")) {
            list = tag.getList("playerLayerIndex", 10);
            for (i = 0; i < list.size(); ++i) {
                entry = list.getCompound(i);
                manager.playerLayerIndex.put(entry.getUUID("player"), entry.getInt("layer"));
            }
        }
        return manager;
    }

    public CompoundTag save(CompoundTag tag) {
        if (this.activeSpaceId != null) {
            tag.putUUID("activeSpaceId", this.activeSpaceId);
        }
        ListTag spaceList = new ListTag();
        for (LayerSpace layerSpace : this.spaces.values()) {
            spaceList.add(layerSpace.save());
        }
        tag.put("spaces", (Tag)spaceList);
        ListTag pos1List = new ListTag();
        for (Map.Entry<UUID, BlockPos> entry : this.playerPos1.entrySet()) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putUUID("player", entry.getKey());
            compoundTag.putLong("pos", entry.getValue().asLong());
            pos1List.add(compoundTag);
        }
        tag.put("playerPos1", (Tag)pos1List);
        ListTag listTag = new ListTag();
        for (Map.Entry<UUID, BlockPos> entry : this.playerPos2.entrySet()) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putUUID("player", entry.getKey());
            compoundTag.putLong("pos", entry.getValue().asLong());
            listTag.add(compoundTag);
        }
        tag.put("playerPos2", (Tag)listTag);
        ListTag listTag2 = new ListTag();
        for (Map.Entry<UUID, UUID> entry : this.playerGlueGroup.entrySet()) {
            CompoundTag e = new CompoundTag();
            e.putUUID("player", entry.getKey());
            e.putUUID("groupId", entry.getValue());
            listTag2.add(e);
        }
        tag.put("playerGlueGroup", (Tag)listTag2);
        ListTag listTag3 = new ListTag();
        for (Map.Entry<UUID, Integer> entry : this.playerLayerIndex.entrySet()) {
            CompoundTag e = new CompoundTag();
            e.putUUID("player", entry.getKey());
            e.putInt("layer", entry.getValue().intValue());
            listTag3.add(e);
        }
        tag.put("playerLayerIndex", (Tag)listTag3);
        return tag;
    }

    public LayerSpace createSpace(String name) {
        LayerSpace space = new LayerSpace(name);
        this.spaces.put(space.getId(), space);
        if (this.activeSpaceId == null) {
            this.activeSpaceId = space.getId();
        }
        this.setDirty();
        return space;
    }

    public void removeSpace(UUID spaceId) {
        this.spaces.remove(spaceId);
        if (this.activeSpaceId != null && this.activeSpaceId.equals(spaceId)) {
            this.activeSpaceId = this.spaces.isEmpty() ? null : this.spaces.keySet().iterator().next();
        }
        this.setDirty();
    }

    public LayerSpace getActiveSpace() {
        if (this.activeSpaceId == null) {
            return null;
        }
        return this.spaces.get(this.activeSpaceId);
    }

    public void setActiveSpace(UUID spaceId) {
        this.activeSpaceId = spaceId;
        this.setDirty();
    }

    public LayerSpace getSpace(UUID spaceId) {
        return this.spaces.get(spaceId);
    }

    public Collection<LayerSpace> getSpaces() {
        return this.spaces.values();
    }

    public void setPlayerPos1(UUID playerUUID, BlockPos pos) {
        this.playerPos1.put(playerUUID, pos);
        this.setDirty();
    }

    public void setPlayerPos2(UUID playerUUID, BlockPos pos) {
        this.playerPos2.put(playerUUID, pos);
        this.setDirty();
    }

    public BlockPos getPlayerPos1(UUID playerUUID) {
        return this.playerPos1.get(playerUUID);
    }

    public BlockPos getPlayerPos2(UUID playerUUID) {
        return this.playerPos2.get(playerUUID);
    }

    public void clearPlayerSelection(UUID playerUUID) {
        this.playerPos1.remove(playerUUID);
        this.playerPos2.remove(playerUUID);
        this.setDirty();
    }

    public void setPlayerGlueGroup(UUID playerUUID, UUID groupId) {
        this.playerGlueGroup.put(playerUUID, groupId);
        this.setDirty();
    }

    public UUID getPlayerGlueGroup(UUID playerUUID) {
        return this.playerGlueGroup.get(playerUUID);
    }

    public void setPlayerLayerIndex(UUID playerUUID, int layerIndex) {
        this.playerLayerIndex.put(playerUUID, layerIndex);
        this.setDirty();
    }

    public int getPlayerLayerIndex(UUID playerUUID) {
        return this.playerLayerIndex.getOrDefault(playerUUID, 0);
    }

    public void clearPlayerLayer(UUID playerUUID) {
        this.playerLayerIndex.remove(playerUUID);
        this.setDirty();
    }

    public boolean isInAnySharedRegion(BlockPos pos) {
        for (LayerSpace space : this.spaces.values()) {
            if (!space.isInSharedRegion(pos)) continue;
            return true;
        }
        return false;
    }

    public UUID getActiveSpaceId() {
        return this.activeSpaceId;
    }
}

