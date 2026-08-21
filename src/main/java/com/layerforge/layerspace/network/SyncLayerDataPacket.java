/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.network.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SyncLayerDataPacket {
    private final CompoundTag data;
    private final CompoundTag extraData;

    public SyncLayerDataPacket(CompoundTag data) {
        this.data = data;
        this.extraData = null;
    }

    public SyncLayerDataPacket(CompoundTag data, CompoundTag extraData) {
        this.data = data;
        this.extraData = extraData;
    }

    public static void encode(SyncLayerDataPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data);
        buf.writeBoolean(msg.extraData != null);
        if (msg.extraData != null) {
            buf.writeNbt(msg.extraData);
        }
    }

    public static SyncLayerDataPacket decode(FriendlyByteBuf buf) {
        CompoundTag data = buf.readNbt();
        boolean hasExtra = buf.readBoolean();
        CompoundTag extraData = hasExtra ? buf.readNbt() : null;
        return new SyncLayerDataPacket(data, extraData);
    }

    public static void handle(SyncLayerDataPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (((NetworkEvent.Context)ctx.get()).getDirection().getReceptionSide().isClient()) {
                ClientPacketHandler.handleSyncData(msg.data, msg.extraData);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public CompoundTag getData() {
        return this.data;
    }

    public CompoundTag getExtraData() {
        return this.extraData;
    }
}

