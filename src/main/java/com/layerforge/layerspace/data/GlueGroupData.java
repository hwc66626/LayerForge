package com.layerforge.layerspace.data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;

public class GlueGroupData {
    private final UUID id;
    private final Set<BlockPos> blocks = new HashSet<>();
    private UUID layerId;

    public GlueGroupData(UUID layerId) {
        this.id = UUID.randomUUID();
        this.layerId = layerId;
    }

    public GlueGroupData(CompoundTag tag) {
        this.id = tag.getUUID("id");
        this.layerId = tag.getUUID("layerId");
        ListTag blockList = tag.getList("blocks", Tag.TAG_LONG);
        for (int i = 0; i < blockList.size(); i++) {
            this.blocks.add(BlockPos.of(((LongTag) blockList.get(i)).getAsLong()));
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putUUID("layerId", this.layerId);
        ListTag blockList = new ListTag();
        for (BlockPos pos : this.blocks) {
            blockList.add(LongTag.valueOf(pos.asLong()));
        }
        tag.put("blocks", blockList);
        return tag;
    }

    public void addBlock(BlockPos pos) {
        this.blocks.add(pos.immutable());
    }

    public void removeBlock(BlockPos pos) {
        this.blocks.remove(pos);
    }

    public boolean contains(BlockPos pos) {
        return this.blocks.contains(pos);
    }

    public Set<BlockPos> getBlocks() {
        return this.blocks;
    }

    public int size() {
        return this.blocks.size();
    }

    public UUID getId() {
        return this.id;
    }

    public UUID getLayerId() {
        return this.layerId;
    }
}
