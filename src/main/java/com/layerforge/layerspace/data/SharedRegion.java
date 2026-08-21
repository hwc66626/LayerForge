/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.IntTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.LongTag
 *  net.minecraft.nbt.Tag
 */
package com.layerforge.layerspace.data;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;

public class SharedRegion {
    private final UUID id;
    private String name;
    private BlockPos pos1;
    private BlockPos pos2;
    private boolean enabled;
    private int sourceLayer;
    private Set<Integer> targetLayers;
    private Set<Long> sharedBlocks;

    public SharedRegion(String name, BlockPos pos1, BlockPos pos2) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.enabled = true;
        this.sourceLayer = 0;
        this.targetLayers = new HashSet<Integer>();
        this.sharedBlocks = new HashSet<Long>();
        this.initBlockSet();
    }

    public SharedRegion(String name, BlockPos pos1, BlockPos pos2, int sourceLayer, Set<Integer> targetLayers) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.enabled = true;
        this.sourceLayer = sourceLayer;
        this.targetLayers = targetLayers != null ? new HashSet<Integer>(targetLayers) : new HashSet();
        this.sharedBlocks = new HashSet<Long>();
        this.initBlockSet();
    }

    public SharedRegion(CompoundTag tag) {
        int i;
        this.id = tag.getUUID("id");
        this.name = tag.getString("name");
        this.pos1 = BlockPos.of((long)tag.getLong("pos1"));
        this.pos2 = BlockPos.of((long)tag.getLong("pos2"));
        this.enabled = tag.getBoolean("enabled");
        this.sourceLayer = tag.contains("sourceLayer") ? tag.getInt("sourceLayer") : 0;
        this.targetLayers = new HashSet<Integer>();
        if (tag.contains("targetLayers")) {
            ListTag list = tag.getList("targetLayers", 3);
            for (i = 0; i < list.size(); ++i) {
                this.targetLayers.add(list.getInt(i));
            }
        }
        this.sharedBlocks = new HashSet<Long>();
        if (tag.contains("sharedBlocks")) {
            ListTag blockList = tag.getList("sharedBlocks", 4);
            for (i = 0; i < blockList.size(); ++i) {
                this.sharedBlocks.add(((LongTag)blockList.get(i)).getAsLong());
            }
        } else {
            this.initBlockSet();
        }
    }

    private void initBlockSet() {
        if (this.sharedBlocks == null) {
            this.sharedBlocks = new HashSet<Long>();
        }
        BlockPos min = this.getMin();
        BlockPos max = this.getMax();
        for (int x = min.getX(); x <= max.getX(); ++x) {
            for (int y = min.getY(); y <= max.getY(); ++y) {
                for (int z = min.getZ(); z <= max.getZ(); ++z) {
                    this.sharedBlocks.add(new BlockPos(x, y, z).asLong());
                }
            }
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putString("name", this.name);
        tag.putLong("pos1", this.pos1.asLong());
        tag.putLong("pos2", this.pos2.asLong());
        tag.putBoolean("enabled", this.enabled);
        tag.putInt("sourceLayer", this.sourceLayer);
        ListTag list = new ListTag();
        for (int layer : this.targetLayers) {
            list.add(IntTag.valueOf((int)layer));
        }
        tag.put("targetLayers", (Tag)list);
        ListTag blockList = new ListTag();
        if (this.sharedBlocks != null) {
            for (long blockPos : this.sharedBlocks) {
                blockList.add(LongTag.valueOf((long)blockPos));
            }
        }
        tag.put("sharedBlocks", (Tag)blockList);
        return tag;
    }

    public boolean contains(BlockPos pos) {
        if (this.sharedBlocks != null && !this.sharedBlocks.isEmpty()) {
            return this.sharedBlocks.contains(pos.asLong());
        }
        BlockPos min = this.getMin();
        BlockPos max = this.getMax();
        return pos.getX() >= min.getX() && pos.getX() <= max.getX() && pos.getY() >= min.getY() && pos.getY() <= max.getY() && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public boolean isWithinBounds(BlockPos pos) {
        BlockPos min = this.getMin();
        BlockPos max = this.getMax();
        return pos.getX() >= min.getX() && pos.getX() <= max.getX() && pos.getY() >= min.getY() && pos.getY() <= max.getY() && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public boolean addSharedBlock(BlockPos pos) {
        if (!this.isWithinBounds(pos)) {
            return false;
        }
        if (this.sharedBlocks == null) {
            this.sharedBlocks = new HashSet<Long>();
        }
        return this.sharedBlocks.add(pos.asLong());
    }

    public boolean removeSharedBlock(BlockPos pos) {
        if (this.sharedBlocks == null) {
            return false;
        }
        return this.sharedBlocks.remove(pos.asLong());
    }

    public boolean hasSharedBlocks() {
        return this.sharedBlocks != null && !this.sharedBlocks.isEmpty();
    }

    public int getSharedBlockCount() {
        return this.sharedBlocks != null ? this.sharedBlocks.size() : 0;
    }

    public Set<Long> getSharedBlocks() {
        return this.sharedBlocks != null ? Collections.unmodifiableSet(this.sharedBlocks) : Collections.emptySet();
    }

    public void mergeFrom(SharedRegion other) {
        if (other.sharedBlocks != null) {
            if (this.sharedBlocks == null) {
                this.sharedBlocks = new HashSet<Long>();
            }
            this.sharedBlocks.addAll(other.sharedBlocks);
        }
        BlockPos otherMin = other.getMin();
        BlockPos otherMax = other.getMax();
        BlockPos thisMin = this.getMin();
        BlockPos thisMax = this.getMax();
        this.pos1 = new BlockPos(Math.min(thisMin.getX(), otherMin.getX()), Math.min(thisMin.getY(), otherMin.getY()), Math.min(thisMin.getZ(), otherMin.getZ()));
        this.pos2 = new BlockPos(Math.max(thisMax.getX(), otherMax.getX()), Math.max(thisMax.getY(), otherMax.getY()), Math.max(thisMax.getZ(), otherMax.getZ()));
        this.targetLayers.addAll(other.targetLayers);
        if (this.sourceLayer != other.sourceLayer) {
            this.targetLayers.add(other.sourceLayer);
        }
    }

    public boolean overlaps(SharedRegion other) {
        BlockPos min1 = this.getMin();
        BlockPos max1 = this.getMax();
        BlockPos min2 = other.getMin();
        BlockPos max2 = other.getMax();
        return min1.getX() <= max2.getX() && max1.getX() >= min2.getX() && min1.getY() <= max2.getY() && max1.getY() >= min2.getY() && min1.getZ() <= max2.getZ() && max1.getZ() >= min2.getZ();
    }

    public boolean isLayerCompatible(SharedRegion other) {
        return this.sourceLayer == other.sourceLayer && this.targetLayers.equals(other.targetLayers);
    }

    public BlockPos getMin() {
        return new BlockPos(Math.min(this.pos1.getX(), this.pos2.getX()), Math.min(this.pos1.getY(), this.pos2.getY()), Math.min(this.pos1.getZ(), this.pos2.getZ()));
    }

    public BlockPos getMax() {
        return new BlockPos(Math.max(this.pos1.getX(), this.pos2.getX()), Math.max(this.pos1.getY(), this.pos2.getY()), Math.max(this.pos1.getZ(), this.pos2.getZ()));
    }

    public long getVolume() {
        BlockPos min = this.getMin();
        BlockPos max = this.getMax();
        return (long)(max.getX() - min.getX() + 1) * (long)(max.getY() - min.getY() + 1) * (long)(max.getZ() - min.getZ() + 1);
    }

    public boolean isLayerInvolved(int layerIndex) {
        if (layerIndex < 0) {
            return false;
        }
        if (layerIndex == this.sourceLayer) {
            return true;
        }
        if (this.targetLayers.isEmpty()) {
            return true;
        }
        return this.targetLayers.contains(layerIndex);
    }

    public boolean appliesToLayer(int layerIndex) {
        return this.isLayerInvolved(layerIndex);
    }

    public Set<Integer> getInvolvedLayers(int totalLayers) {
        HashSet<Integer> result = new HashSet<Integer>();
        result.add(this.sourceLayer);
        if (this.targetLayers.isEmpty()) {
            for (int i = 0; i < totalLayers; ++i) {
                result.add(i);
            }
        } else {
            result.addAll(this.targetLayers);
        }
        return result;
    }

    public boolean isSharedBetweenLayers(int from, int to) {
        return this.isLayerInvolved(from) && this.isLayerInvolved(to);
    }

    public Set<Integer> getSyncTargets(int fromLayer, int totalLayers) {
        if (fromLayer < 0) {
            return new HashSet<Integer>();
        }
        Set<Integer> involved = this.getInvolvedLayers(totalLayers);
        involved.remove(fromLayer);
        return involved;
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

    public BlockPos getPos1() {
        return this.pos1;
    }

    public void setPos1(BlockPos pos1) {
        this.pos1 = pos1;
    }

    public BlockPos getPos2() {
        return this.pos2;
    }

    public void setPos2(BlockPos pos2) {
        this.pos2 = pos2;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getSourceLayer() {
        return this.sourceLayer;
    }

    public void setSourceLayer(int sourceLayer) {
        this.sourceLayer = sourceLayer;
    }

    public Set<Integer> getTargetLayers() {
        return this.targetLayers;
    }

    public void setTargetLayers(Set<Integer> targetLayers) {
        this.targetLayers = targetLayers != null ? new HashSet<Integer>(targetLayers) : new HashSet();
    }
}

