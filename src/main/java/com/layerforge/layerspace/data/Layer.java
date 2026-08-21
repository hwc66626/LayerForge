package com.layerforge.layerspace.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class Layer {
    private final UUID id;
    private String name;
    private int color;
    private boolean active;
    private boolean visible;
    private boolean locked;
    private final Map<UUID, GlueGroupData> glueGroups = new HashMap<>();

    public Layer(String name, int color) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.color = color;
        this.active = false;
        this.visible = true;
        this.locked = false;
    }

    public Layer(CompoundTag tag) {
        this.id = tag.getUUID("id");
        this.name = tag.getString("name");
        this.color = tag.getInt("color");
        this.active = tag.getBoolean("active");
        this.visible = tag.getBoolean("visible");
        this.locked = tag.getBoolean("locked");
        ListTag glueList = tag.getList("glueGroups", Tag.TAG_COMPOUND);
        for (int i = 0; i < glueList.size(); i++) {
            CompoundTag glueTag = glueList.getCompound(i);
            UUID glueId = glueTag.getUUID("id");
            this.glueGroups.put(glueId, new GlueGroupData(glueTag));
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putString("name", this.name);
        tag.putInt("color", this.color);
        tag.putBoolean("active", this.active);
        tag.putBoolean("visible", this.visible);
        tag.putBoolean("locked", this.locked);
        ListTag glueList = new ListTag();
        for (GlueGroupData group : this.glueGroups.values()) {
            glueList.add(group.save());
        }
        tag.put("glueGroups", glueList);
        return tag;
    }

    public void addGlueGroup(GlueGroupData group) {
        this.glueGroups.put(group.getId(), group);
    }

    public GlueGroupData removeGlueGroup(UUID groupId) {
        return this.glueGroups.remove(groupId);
    }

    public Map<UUID, GlueGroupData> getGlueGroups() {
        return this.glueGroups;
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

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
