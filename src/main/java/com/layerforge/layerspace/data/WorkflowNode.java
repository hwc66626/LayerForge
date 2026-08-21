/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package com.layerforge.layerspace.data;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public class WorkflowNode {
    private final UUID id;
    private NodeType type;
    private String label;
    private int x;
    private int y;
    private UUID dataId;
    private int color;

    public WorkflowNode(NodeType type, String label, int x, int y) {
        this.id = UUID.randomUUID();
        this.type = type;
        this.label = label;
        this.x = x;
        this.y = y;
        this.dataId = null;
        this.color = WorkflowNode.getDefaultColor(type);
    }

    public WorkflowNode(CompoundTag tag) {
        this.id = tag.getUUID("id");
        this.type = NodeType.valueOf(tag.getString("type"));
        this.label = tag.getString("label");
        this.x = tag.getInt("x");
        this.y = tag.getInt("y");
        this.dataId = tag.hasUUID("dataId") ? tag.getUUID("dataId") : null;
        this.color = tag.contains("color") ? tag.getInt("color") : WorkflowNode.getDefaultColor(this.type);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putString("type", this.type.name());
        tag.putString("label", this.label);
        tag.putInt("x", this.x);
        tag.putInt("y", this.y);
        if (this.dataId != null) {
            tag.putUUID("dataId", this.dataId);
        }
        tag.putInt("color", this.color);
        return tag;
    }

    private static int getDefaultColor(NodeType type) {
        switch (type) {
            case SPACE: {
                return 4886745;
            }
            case LAYER: {
                return 7061337;
            }
            case SHARED_REGION: {
                return 16098851;
            }
            case GLUE_GROUP: {
                return 12390624;
            }
            case INPUT: {
                return 15223370;
            }
            case OUTPUT: {
                return 8311585;
            }
        }
        return 0xFFFFFF;
    }

    public UUID getId() {
        return this.id;
    }

    public NodeType getType() {
        return this.type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public String getLabel() {
        return this.label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public UUID getDataId() {
        return this.dataId;
    }

    public void setDataId(UUID dataId) {
        this.dataId = dataId;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public static enum NodeType {
        SPACE,
        LAYER,
        SHARED_REGION,
        GLUE_GROUP,
        INPUT,
        OUTPUT;

    }
}

