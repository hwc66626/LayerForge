/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 */
package com.layerforge.layerspace.data;

import com.layerforge.layerspace.data.Layer;
import com.layerforge.layerspace.data.SharedRegion;
import com.layerforge.layerspace.data.WorkflowConnection;
import com.layerforge.layerspace.data.WorkflowNode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class LayerSpace {
    private final UUID id;
    private String name;
    private final Map<UUID, Layer> layers;
    private final Map<UUID, SharedRegion> sharedRegions;
    private UUID activeLayerId;
    private BlockPos origin;
    private final List<WorkflowNode> workflowNodes;
    private final List<WorkflowConnection> workflowConnections;

    public LayerSpace(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.layers = new LinkedHashMap<UUID, Layer>();
        this.sharedRegions = new LinkedHashMap<UUID, SharedRegion>();
        this.origin = BlockPos.ZERO;
        this.workflowNodes = new ArrayList<WorkflowNode>();
        this.workflowConnections = new ArrayList<WorkflowConnection>();
        Layer baseLayer = new Layer("\u57fa\u7840\u5c42", 0xFFFFFF);
        this.layers.put(baseLayer.getId(), baseLayer);
        this.activeLayerId = baseLayer.getId();
    }

    public LayerSpace(CompoundTag tag) {
        int i;
        ListTag list;
        this.id = tag.getUUID("id");
        this.name = tag.getString("name");
        this.layers = new LinkedHashMap<UUID, Layer>();
        if (tag.contains("layers")) {
            list = tag.getList("layers", 10);
            for (i = 0; i < list.size(); ++i) {
                Layer layer = new Layer(list.getCompound(i));
                this.layers.put(layer.getId(), layer);
            }
        }
        this.sharedRegions = new LinkedHashMap<UUID, SharedRegion>();
        if (tag.contains("sharedRegions")) {
            list = tag.getList("sharedRegions", 10);
            for (i = 0; i < list.size(); ++i) {
                SharedRegion region = new SharedRegion(list.getCompound(i));
                this.sharedRegions.put(region.getId(), region);
            }
        }
        this.activeLayerId = tag.hasUUID("activeLayerId") ? tag.getUUID("activeLayerId") : null;
        this.origin = tag.contains("origin") ? BlockPos.of((long)tag.getLong("origin")) : BlockPos.ZERO;
        this.workflowNodes = new ArrayList<WorkflowNode>();
        if (tag.contains("workflowNodes")) {
            list = tag.getList("workflowNodes", 10);
            for (i = 0; i < list.size(); ++i) {
                this.workflowNodes.add(new WorkflowNode(list.getCompound(i)));
            }
        }
        this.workflowConnections = new ArrayList<WorkflowConnection>();
        if (tag.contains("workflowConnections")) {
            list = tag.getList("workflowConnections", 10);
            for (i = 0; i < list.size(); ++i) {
                this.workflowConnections.add(new WorkflowConnection(list.getCompound(i)));
            }
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putString("name", this.name);
        ListTag layerList = new ListTag();
        for (Layer layer : this.layers.values()) {
            layerList.add(layer.save());
        }
        tag.put("layers", (Tag)layerList);
        ListTag regionList = new ListTag();
        for (SharedRegion sharedRegion : this.sharedRegions.values()) {
            regionList.add(sharedRegion.save());
        }
        tag.put("sharedRegions", (Tag)regionList);
        if (this.activeLayerId != null) {
            tag.putUUID("activeLayerId", this.activeLayerId);
        }
        tag.putLong("origin", this.origin.asLong());
        ListTag listTag = new ListTag();
        for (WorkflowNode node : this.workflowNodes) {
            listTag.add(node.save());
        }
        tag.put("workflowNodes", (Tag)listTag);
        ListTag listTag2 = new ListTag();
        for (WorkflowConnection conn : this.workflowConnections) {
            listTag2.add(conn.save());
        }
        tag.put("workflowConnections", (Tag)listTag2);
        return tag;
    }

    public Layer addLayer(String name, int color) {
        if (this.layers.size() >= 17) {
            return null;
        }
        Layer layer = new Layer(name, color);
        this.layers.put(layer.getId(), layer);
        return layer;
    }

    public SharedRegion addSharedRegion(String name, BlockPos pos1, BlockPos pos2) {
        SharedRegion newRegion = new SharedRegion(name, pos1, pos2);
        return this.addSharedRegionInternal(newRegion);
    }

    public SharedRegion addSharedRegion(String name, BlockPos pos1, BlockPos pos2, int sourceLayer, Set<Integer> targetLayers) {
        SharedRegion newRegion = new SharedRegion(name, pos1, pos2, sourceLayer, targetLayers);
        return this.addSharedRegionInternal(newRegion);
    }

    private SharedRegion addSharedRegionInternal(SharedRegion newRegion) {
        ArrayList<SharedRegion> toMerge = new ArrayList<SharedRegion>();
        for (SharedRegion existing : this.sharedRegions.values()) {
            if (!existing.overlaps(newRegion)) continue;
            toMerge.add(existing);
        }
        if (toMerge.isEmpty()) {
            this.sharedRegions.put(newRegion.getId(), newRegion);
            return newRegion;
        }
        SharedRegion merged = (SharedRegion)toMerge.get(0);
        merged.mergeFrom(newRegion);
        for (int i = 1; i < toMerge.size(); ++i) {
            SharedRegion other = (SharedRegion)toMerge.get(i);
            merged.mergeFrom(other);
            this.sharedRegions.remove(other.getId());
        }
        return merged;
    }

    public boolean removeBlockFromAllRegions(BlockPos pos) {
        boolean removed = false;
        ArrayList<UUID> emptyRegions = new ArrayList<UUID>();
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.contains(pos)) continue;
            region.removeSharedBlock(pos);
            removed = true;
            if (region.hasSharedBlocks()) continue;
            emptyRegions.add(region.getId());
        }
        for (UUID id : emptyRegions) {
            this.sharedRegions.remove(id);
        }
        return removed;
    }

    public boolean addBlockToAllRegions(BlockPos pos, int layerIndex) {
        boolean added = false;
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isLayerInvolved(layerIndex) || !region.isWithinBounds(pos) || !region.addSharedBlock(pos)) continue;
            added = true;
        }
        return added;
    }

    public void moveBlockInRegions(BlockPos oldPos, BlockPos newPos, int layerIndex) {
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isLayerInvolved(layerIndex)) continue;
            if (region.contains(oldPos)) {
                region.removeSharedBlock(oldPos);
            }
            if (!region.isWithinBounds(newPos)) continue;
            region.addSharedBlock(newPos);
        }
    }

    public int cleanupEmptyRegions() {
        int removed = 0;
        Iterator<Map.Entry<UUID, SharedRegion>> it = this.sharedRegions.entrySet().iterator();
        while (it.hasNext()) {
            SharedRegion region = it.next().getValue();
            if (region.hasSharedBlocks()) continue;
            it.remove();
            ++removed;
        }
        return removed;
    }

    public int getLayerIndex(UUID layerId) {
        int index = 0;
        for (UUID id : this.layers.keySet()) {
            if (id.equals(layerId)) {
                return index;
            }
            ++index;
        }
        return -1;
    }

    public Layer getLayerByIndex(int index) {
        int i = 0;
        for (Layer layer : this.layers.values()) {
            if (i == index) {
                return layer;
            }
            ++i;
        }
        return null;
    }

    public Layer removeLayer(UUID layerId) {
        Layer removed = this.layers.remove(layerId);
        if (removed != null && this.activeLayerId != null && this.activeLayerId.equals(layerId)) {
            this.activeLayerId = this.layers.isEmpty() ? null : this.layers.keySet().iterator().next();
        }
        return removed;
    }

    public void setActiveLayer(UUID layerId) {
        this.activeLayerId = layerId;
    }

    public Layer getActiveLayer() {
        if (this.activeLayerId == null) {
            return null;
        }
        return this.layers.get(this.activeLayerId);
    }

    public boolean isInSharedRegion(BlockPos pos) {
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isEnabled() || !region.contains(pos)) continue;
            return true;
        }
        return false;
    }

    public boolean isInSharedRegion(BlockPos pos, int layerIndex) {
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isEnabled() || !region.contains(pos) || !region.isLayerInvolved(layerIndex)) continue;
            return true;
        }
        return false;
    }

    public List<SharedRegion> getSharedRegionsContaining(BlockPos pos) {
        ArrayList<SharedRegion> result = new ArrayList<SharedRegion>();
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isEnabled() || !region.contains(pos)) continue;
            result.add(region);
        }
        return result;
    }

    public List<SharedRegion> getSharedRegionsContaining(BlockPos pos, int layerIndex) {
        ArrayList<SharedRegion> result = new ArrayList<SharedRegion>();
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isEnabled() || !region.contains(pos) || !region.isLayerInvolved(layerIndex)) continue;
            result.add(region);
        }
        return result;
    }

    public List<SharedRegion> getSharedRegionsForLayer(int layerIndex) {
        ArrayList<SharedRegion> result = new ArrayList<SharedRegion>();
        for (SharedRegion region : this.sharedRegions.values()) {
            if (!region.isEnabled() || !region.isLayerInvolved(layerIndex)) continue;
            result.add(region);
        }
        return result;
    }

    public SharedRegion removeSharedRegion(UUID regionId) {
        return this.sharedRegions.remove(regionId);
    }

    public void addWorkflowNode(WorkflowNode node) {
        this.workflowNodes.add(node);
    }

    public void removeWorkflowNode(UUID nodeId) {
        this.workflowNodes.removeIf(node -> node.getId().equals(nodeId));
        this.workflowConnections.removeIf(conn -> conn.getFromNodeId().equals(nodeId) || conn.getToNodeId().equals(nodeId));
    }

    public void addWorkflowConnection(WorkflowConnection connection) {
        this.workflowConnections.add(connection);
    }

    public void removeWorkflowConnection(UUID connectionId) {
        this.workflowConnections.removeIf(conn -> conn.getId().equals(connectionId));
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<UUID, Layer> getLayers() {
        return this.layers;
    }

    public Map<UUID, SharedRegion> getSharedRegions() {
        return this.sharedRegions;
    }

    public UUID getActiveLayerId() {
        return this.activeLayerId;
    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public void setOrigin(BlockPos origin) {
        this.origin = origin;
    }

    public List<WorkflowNode> getWorkflowNodes() {
        return this.workflowNodes;
    }

    public List<WorkflowConnection> getWorkflowConnections() {
        return this.workflowConnections;
    }
}

