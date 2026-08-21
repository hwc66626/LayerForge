package com.layerforge.layerspace.data;

import java.util.UUID;

import net.minecraft.nbt.CompoundTag;

public class WorkflowConnection {

    private final UUID id;
    private UUID fromNodeId;
    private UUID toNodeId;
    private int fromPort;
    private int toPort;
    private String connectionType;

    public WorkflowConnection(UUID fromNodeId, UUID toNodeId) {
        this.id = UUID.randomUUID();
        this.fromNodeId = fromNodeId;
        this.toNodeId = toNodeId;
        this.fromPort = 0;
        this.toPort = 0;
        this.connectionType = "default";
    }

    public WorkflowConnection(UUID fromNodeId, UUID toNodeId, int fromPort, int toPort, String connectionType) {
        this.id = UUID.randomUUID();
        this.fromNodeId = fromNodeId;
        this.toNodeId = toNodeId;
        this.fromPort = fromPort;
        this.toPort = toPort;
        this.connectionType = connectionType != null ? connectionType : "default";
    }

    public WorkflowConnection(CompoundTag tag) {
        this.id = tag.getUUID("id");
        this.fromNodeId = tag.getUUID("fromNodeId");
        this.toNodeId = tag.getUUID("toNodeId");
        this.fromPort = tag.contains("fromPort") ? tag.getInt("fromPort") : 0;
        this.toPort = tag.contains("toPort") ? tag.getInt("toPort") : 0;
        this.connectionType = tag.contains("connectionType") ? tag.getString("connectionType") : "default";
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", this.id);
        tag.putUUID("fromNodeId", this.fromNodeId);
        tag.putUUID("toNodeId", this.toNodeId);
        tag.putInt("fromPort", this.fromPort);
        tag.putInt("toPort", this.toPort);
        tag.putString("connectionType", this.connectionType);
        return tag;
    }

    public UUID getId() {
        return this.id;
    }

    public UUID getFromNodeId() {
        return this.fromNodeId;
    }

    public UUID getToNodeId() {
        return this.toNodeId;
    }

    public int getFromPort() {
        return this.fromPort;
    }

    public void setFromPort(int fromPort) {
        this.fromPort = fromPort;
    }

    public int getToPort() {
        return this.toPort;
    }

    public void setToPort(int toPort) {
        this.toPort = toPort;
    }

    public String getConnectionType() {
        return this.connectionType;
    }

    public void setConnectionType(String connectionType) {
        this.connectionType = connectionType;
    }
}
