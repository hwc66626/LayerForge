/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.layerforge.layerspace.network;

import com.layerforge.layerspace.client.ClientModeManager;
import com.layerforge.layerspace.client.screen.SharedBlockManagerScreen;
import com.layerforge.layerspace.client.screen.WorkflowScreen;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class ClientPacketHandler {
    public static void handleOpenWorkflow(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.execute(() -> {
                WorkflowScreen screen = new WorkflowScreen(data);
                mc.setScreen((Screen)screen);
            });
        }
    }

    public static void handleSharedBlockManagement(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.execute(() -> {
                SharedBlockManagerScreen screen = new SharedBlockManagerScreen(data);
                mc.setScreen((Screen)screen);
            });
        }
    }

    public static void handleSyncData(CompoundTag data, CompoundTag extraData) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            mc.execute(() -> {
                Screen currentScreen = mc.screen;
                if (currentScreen instanceof WorkflowScreen) {
                    WorkflowScreen workflowScreen = (WorkflowScreen)currentScreen;
                    workflowScreen.updateData(data);
                }
                if (extraData != null) {
                    String layerName = extraData.getString("layerName");
                    int layerColor = extraData.getInt("layerColor");
                    int layerIndex = extraData.getInt("layerIndex");
                    int totalLayers = extraData.getInt("totalLayers");
                    int glueGroupSize = extraData.getInt("glueGroupSize");
                    boolean hasGlueGroup = extraData.getBoolean("hasGlueGroup");
                    ClientModeManager.updateLayerInfo(layerName, layerColor, layerIndex, totalLayers);
                    ClientModeManager.setGlueGroupInfo(glueGroupSize, hasGlueGroup);
                    if (extraData.contains("renderRegions")) {
                        ListTag regionsList = extraData.getList("renderRegions", 10);
                        ArrayList<ClientModeManager.RegionRenderData> regions = new ArrayList<ClientModeManager.RegionRenderData>();
                        for (int i = 0; i < regionsList.size(); ++i) {
                            CompoundTag rTag = regionsList.getCompound(i);
                            regions.add(new ClientModeManager.RegionRenderData(rTag.getString("name"), rTag.getInt("minX"), rTag.getInt("minY"), rTag.getInt("minZ"), rTag.getInt("maxX"), rTag.getInt("maxY"), rTag.getInt("maxZ")));
                        }
                        ClientModeManager.setRegionRenderData(regions);
                    }
                }
            });
        }
    }

    public static void handleSyncData(CompoundTag data) {
        ClientPacketHandler.handleSyncData(data, null);
    }
}

