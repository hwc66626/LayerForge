/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.data.LayerSpaceManager;
import com.layerforge.layerspace.network.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class OpenWorkflowPacket {
    private final CompoundTag data;

    public OpenWorkflowPacket(CompoundTag data) {
        this.data = data;
    }

    public OpenWorkflowPacket(LayerSpaceManager manager) {
        this.data = manager.save(new CompoundTag());
    }

    public static void encode(OpenWorkflowPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.data);
    }

    public static OpenWorkflowPacket decode(FriendlyByteBuf buf) {
        return new OpenWorkflowPacket(buf.readNbt());
    }

    public static void handle(OpenWorkflowPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (((NetworkEvent.Context)ctx.get()).getDirection().getReceptionSide().isClient()) {
                ClientPacketHandler.handleOpenWorkflow(msg.data);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public CompoundTag getData() {
        return this.data;
    }
}

