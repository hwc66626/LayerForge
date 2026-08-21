/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.PacketDistributor
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.data.Layer;
import com.layerforge.layerspace.data.LayerSpace;
import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.SyncLayerDataPacket;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class SwitchLayerPacket {
    private final UUID layerId;

    public SwitchLayerPacket(UUID layerId) {
        this.layerId = layerId;
    }

    public static void encode(SwitchLayerPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.layerId);
    }

    public static SwitchLayerPacket decode(FriendlyByteBuf buf) {
        return new SwitchLayerPacket(buf.readUUID());
    }

    public static void handle(SwitchLayerPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ((NetworkEvent.Context)ctx.get()).getSender();
            if (player == null) {
                return;
            }
            LayerSpaceManager manager = LayerSpaceManager.get(player.serverLevel());
            LayerSpace space = manager.getActiveSpace();
            if (space != null) {
                space.setActiveLayer(msg.layerId);
                manager.setDirty();
                Layer layer = space.getActiveLayer();
                CompoundTag extraData = new CompoundTag();
                if (layer != null) {
                    ArrayList<UUID> layerIds = new ArrayList<UUID>(space.getLayers().keySet());
                    int idx = 0;
                    for (int i = 0; i < layerIds.size(); ++i) {
                        if (!layerIds.get(i).equals(layer.getId())) continue;
                        idx = i;
                        break;
                    }
                    extraData.putString("layerName", layer.getName());
                    extraData.putInt("layerColor", layer.getColor());
                    extraData.putInt("layerIndex", idx);
                    extraData.putInt("totalLayers", space.getLayers().size());
                    extraData.putInt("glueGroupSize", 0);
                    extraData.putBoolean("hasGlueGroup", false);
                }
                NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new SyncLayerDataPacket(manager.save(new CompoundTag()), extraData));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

