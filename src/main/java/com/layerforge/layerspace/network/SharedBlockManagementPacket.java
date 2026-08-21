/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.IntTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.LongTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.network.ClientPacketHandler;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SharedBlockManagementPacket {
    private final CompoundTag data;

    public SharedBlockManagementPacket(CompoundTag data) {
        this.data = data;
    }

    public static SharedBlockManagementPacket forRegion(UUID regionId, String regionName, int sourceLayer, Set<Integer> targetLayers, int totalLayers, Set<Long> sharedBlocks, long pos1Long, long pos2Long) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("regionId", regionId);
        tag.putString("regionName", regionName);
        tag.putInt("sourceLayer", sourceLayer);
        tag.putInt("totalLayers", totalLayers);
        ListTag targetLayersList = new ListTag();
        for (int layer : targetLayers) {
            targetLayersList.add(IntTag.valueOf((int)layer));
        }
        tag.put("targetLayers", (Tag)targetLayersList);
        ListTag sharedBlocksList = new ListTag();
        for (long block : sharedBlocks) {
            sharedBlocksList.add(LongTag.valueOf((long)block));
        }
        tag.put("sharedBlocks", (Tag)sharedBlocksList);
        tag.putLong("pos1", pos1Long);
        tag.putLong("pos2", pos2Long);
        return new SharedBlockManagementPacket(tag);
    }

    public static void encode(SharedBlockManagementPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data);
    }

    public static SharedBlockManagementPacket decode(FriendlyByteBuf buf) {
        return new SharedBlockManagementPacket(buf.readNbt());
    }

    public static void handle(SharedBlockManagementPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (((NetworkEvent.Context)ctx.get()).getDirection().getReceptionSide().isClient()) {
                ClientPacketHandler.handleSharedBlockManagement(msg.data);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public CompoundTag getData() {
        return this.data;
    }
}

