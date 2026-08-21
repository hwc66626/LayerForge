/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.LayerForgeMod;
import com.layerforge.layerspace.network.OpenWorkflowPacket;
import com.layerforge.layerspace.network.SharedBlockManagementPacket;
import com.layerforge.layerspace.network.SwitchLayerPacket;
import com.layerforge.layerspace.network.SyncLayerDataPacket;
import com.layerforge.layerspace.network.WorkflowActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("layerforge", "main"), () -> "1", "1"::equals, "1"::equals);
    private static int packetId = 0;

    public static void register() {
        int id = 0;
        INSTANCE.registerMessage(id++, OpenWorkflowPacket.class, OpenWorkflowPacket::encode, OpenWorkflowPacket::decode, OpenWorkflowPacket::handle);
        INSTANCE.registerMessage(id++, WorkflowActionPacket.class, WorkflowActionPacket::encode, WorkflowActionPacket::decode, WorkflowActionPacket::handle);
        INSTANCE.registerMessage(id++, SwitchLayerPacket.class, SwitchLayerPacket::encode, SwitchLayerPacket::decode, SwitchLayerPacket::handle);
        INSTANCE.registerMessage(id++, SyncLayerDataPacket.class, SyncLayerDataPacket::encode, SyncLayerDataPacket::decode, SyncLayerDataPacket::handle);
        INSTANCE.registerMessage(id++, SharedBlockManagementPacket.class, SharedBlockManagementPacket::encode, SharedBlockManagementPacket::decode, SharedBlockManagementPacket::handle);
        LayerForgeMod.LOGGER.info("\u7f51\u7edc\u901a\u4fe1\u5df2\u6ce8\u518c\uff0c\u5171 {} \u4e2a\u6570\u636e\u5305\u7c7b\u578b", (Object)id);
    }
}

