/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 */
package com.layerforge.layerspace.client;

import com.layerforge.layerspace.client.ClientModeManager;
import com.layerforge.layerspace.client.UIConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiEvent;

@OnlyIn(value=Dist.CLIENT)
public class LayerHUD {
    private LayerHUD() {
    }

    public static void render(RenderGuiEvent.Post event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ClientModeManager.InteractionMode mode = ClientModeManager.getMode();
        int x = 6;
        int y = 6;
        int width = 220;
        int lineH = 11;
        int lineCount = 3;
        if (ClientModeManager.hasActiveGlueGroup()) {
            ++lineCount;
        }
        if (mode == ClientModeManager.InteractionMode.SELECTION && ClientModeManager.hasBothSelections()) {
            ++lineCount;
        }
        int height = lineCount * lineH + 4;
        guiGraphics.fill(x, y, x + width, y + height, -1072689131);
        guiGraphics.fill(x, y, x + width, y + 1, -11891479);
        int textX = x + 8;
        int textY = y + 4;
        guiGraphics.drawString(mc.font, UIConstants.formatMessage("\u00a7e[LayerForge] ", ClientModeManager.getCurrentLayerName()), textX, textY, -8080);
        guiGraphics.drawString(mc.font, UIConstants.formatMessage("\u00a77", "\u5c42 ") + (ClientModeManager.getCurrentLayerIndex() + 1) + " / " + ClientModeManager.getTotalLayers(), textX, textY += lineH, -5592406);
        guiGraphics.drawString(mc.font, UIConstants.formatMessage("\u00a77", "\u6a21\u5f0f: ") + mode.getDisplayName(), textX, textY += lineH, mode.getColor());
        textY += lineH;
        if (ClientModeManager.hasActiveGlueGroup()) {
            guiGraphics.drawString(mc.font, UIConstants.formatMessage("\u00a76", "\u80f6\u6c34\u7ec4: ") + ClientModeManager.getCurrentGlueGroupSize() + " \u65b9\u5757", textX, textY, -14592);
            textY += lineH;
        }
        if (mode == ClientModeManager.InteractionMode.SELECTION && ClientModeManager.hasBothSelections()) {
            guiGraphics.drawString(mc.font, UIConstants.formatMessage("\u00a7b", "\u9009\u62e9\u4f53\u79ef: ") + ClientModeManager.getSelectionVolume(), textX, textY, -16733492);
        }
    }
}

