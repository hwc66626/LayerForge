/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.LongTag
 *  net.minecraft.network.chat.Component
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.layerforge.layerspace.client.screen;

import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.WorkflowActionPacket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class SharedBlockManagerScreen
extends Screen {
    private static final int COLOR_BG = -1072689131;
    private static final int COLOR_TEXT = -1;
    private static final int COLOR_SELECTED = -11891479;
    private static final int COLOR_DIM = -5592406;
    private static final int COLOR_HOVER = 0x40FFFFFF;
    private static final int LIST_X = 10;
    private static final int LIST_Y = 30;
    private static final int LIST_W = 200;
    private static final int ROW_HEIGHT = 12;
    private static final int PANEL_X = 220;
    private static final int PANEL_Y = 30;
    private final UUID regionId;
    private final String regionName;
    private int sourceLayer;
    private final int totalLayers;
    private final Set<Integer> targetLayers;
    private final List<Long> sharedBlocks;
    private final BlockPos boxMin;
    private final BlockPos boxMax;
    private int selectedIndex = -1;
    private int scrollOffset = 0;
    private Button removeButton;

    public SharedBlockManagerScreen(CompoundTag data) {
        super((Component)Component.literal((String)"\u5171\u4eab\u65b9\u5757\u7ba1\u7406"));
        this.regionId = data.hasUUID("regionId") ? data.getUUID("regionId") : null;
        this.regionName = data.getString("regionName");
        this.sourceLayer = data.getInt("sourceLayer");
        this.totalLayers = data.getInt("totalLayers");
        this.targetLayers = new HashSet<Integer>();
        ListTag targetList = data.getList("targetLayers", 3);
        for (int i = 0; i < targetList.size(); ++i) {
            this.targetLayers.add(targetList.getInt(i));
        }
        this.sharedBlocks = new ArrayList<Long>();
        ListTag blockList = data.getList("sharedBlocks", 4);
        for (int i = 0; i < blockList.size(); ++i) {
            this.sharedBlocks.add(((LongTag)blockList.get(i)).getAsLong());
        }
        long pos1Long = data.getLong("pos1");
        long pos2Long = data.getLong("pos2");
        int x1 = (int)(pos1Long >> 38);
        int y1 = (int)(pos1Long << 26 >> 52);
        int z1 = (int)(pos1Long << 12 >> 12);
        int x2 = (int)(pos2Long >> 38);
        int y2 = (int)(pos2Long << 26 >> 52);
        int z2 = (int)(pos2Long << 12 >> 12);
        this.boxMin = new BlockPos(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2));
        this.boxMax = new BlockPos(Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }

    protected void init() {
        this.clampScroll();
        int btnY = this.height - 30;
        this.removeButton = Button.builder((Component)Component.literal((String)"\u79fb\u9664\u9009\u4e2d"), b -> this.removeSelected()).bounds(10, btnY, 80, 20).build();
        this.addRenderableWidget(this.removeButton);
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u5207\u6362\u6e90\u5c42"), b -> this.cycleSourceLayer()).bounds(94, btnY, 80, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u5b8c\u6210"), b -> this.onClose()).bounds(178, btnY, 60, 20).build());
        this.updateButtonStates();
    }

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawString(this.font, "\u00a7l\u00a7n\u5171\u4eab\u65b9\u5757\u7ba1\u7406 - " + this.regionName, 10, 10, -1);
        this.renderBlockList(guiGraphics, mouseX, mouseY);
        this.renderPropertiesPanel(guiGraphics);
        guiGraphics.fill(0, this.height - 35, this.width, this.height, -1072689131);
        guiGraphics.fill(0, this.height - 35, this.width, this.height - 34, -11891479);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderBlockList(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int listH = this.getListHeight();
        int listBottom = 30 + listH;
        guiGraphics.fill(10, 30, 210, listBottom, -1072689131);
        guiGraphics.renderOutline(10, 30, 200, listH, -5592406);
        if (this.sharedBlocks.isEmpty()) {
            guiGraphics.drawCenteredString(this.font, "\u65e0\u5171\u4eab\u65b9\u5757", 110, 30 + listH / 2 - 4, -5592406);
            return;
        }
        int visibleRows = this.getVisibleRows();
        int hoverRow = this.getRowAt(mouseX, mouseY);
        int count = this.sharedBlocks.size();
        for (int i = this.scrollOffset; i < count && i - this.scrollOffset < visibleRows; ++i) {
            boolean hovered;
            int rowY = 30 + (i - this.scrollOffset) * 12;
            boolean selected = i == this.selectedIndex;
            boolean bl = hovered = i == hoverRow;
            if (selected) {
                guiGraphics.fill(11, rowY, 209, rowY + 12, -11891479);
            } else if (hovered) {
                guiGraphics.fill(11, rowY, 209, rowY + 12, 0x40FFFFFF);
            }
            String label = this.formatCoord(this.sharedBlocks.get(i));
            int textColor = selected ? -1 : -5592406;
            guiGraphics.drawString(this.font, label, 16, rowY + 2, textColor);
        }
        this.renderScrollbar(guiGraphics, listH);
    }

    private void renderScrollbar(GuiGraphics guiGraphics, int listH) {
        int visibleRows;
        int count = this.sharedBlocks.size();
        int maxScroll = Math.max(0, count - (visibleRows = this.getVisibleRows()));
        if (maxScroll <= 0) {
            return;
        }
        int trackX = 204;
        int trackY = 31;
        int trackH = listH - 2;
        guiGraphics.fill(trackX, trackY, trackX + 4, trackY + trackH, 0x40808080);
        int thumbH = Math.max(16, trackH * visibleRows / count);
        int thumbY = trackY + (trackH - thumbH) * this.scrollOffset / maxScroll;
        guiGraphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbH, -5592406);
    }

    private void renderPropertiesPanel(GuiGraphics guiGraphics) {
        String targetStr;
        int panelW = this.width - 240;
        int panelH = this.getListHeight();
        guiGraphics.fill(220, 30, 220 + panelW, 30 + panelH, -1072689131);
        guiGraphics.renderOutline(220, 30, panelW, panelH, -5592406);
        int x = 228;
        int y = 36;
        guiGraphics.drawString(this.font, "\u00a7n\u00a7l\u533a\u57df\u5c5e\u6027", x, y, -1);
        guiGraphics.drawString(this.font, "\u00a77\u533a\u57df\u540d\u79f0: \u00a7f" + this.regionName, x, y += 16, -1);
        String idStr = this.regionId != null ? this.regionId.toString().substring(0, 8) : "\u672a\u77e5";
        guiGraphics.drawString(this.font, "\u00a77\u533a\u57df ID: \u00a7f" + idStr, x, y += 12, -5592406);
        guiGraphics.drawString(this.font, "\u00a7b\u6e90\u5c42: \u00a7f" + this.sourceLayer, x, y += 16, -1);
        y += 12;
        if (this.targetLayers.isEmpty()) {
            targetStr = "\u5168\u5c42";
        } else {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (int i = 0; i < this.totalLayers; ++i) {
                if (!this.targetLayers.contains(i)) continue;
                if (!first) {
                    sb.append(", ");
                }
                sb.append(i);
                first = false;
            }
            targetStr = sb.toString();
        }
        guiGraphics.drawString(this.font, "\u00a7b\u76ee\u6807\u5c42: \u00a7f" + targetStr, x, y, -1);
        guiGraphics.drawString(this.font, "\u00a7b\u65b9\u5757\u6570: \u00a7f" + this.sharedBlocks.size(), x, y += 12, -1);
        guiGraphics.drawString(this.font, "\u00a77\u8fb9\u754c\u6846:", x, y += 16, -5592406);
        guiGraphics.drawString(this.font, "\u00a7f(" + this.boxMin.getX() + ", " + this.boxMin.getY() + ", " + this.boxMin.getZ() + ")", x + 8, y += 12, -1);
        guiGraphics.drawString(this.font, "\u00a77\u5230 \u00a7f(" + this.boxMax.getX() + ", " + this.boxMax.getY() + ", " + this.boxMax.getZ() + ")", x + 8, y += 12, -1);
        y += 16;
        if (this.selectedIndex >= 0 && this.selectedIndex < this.sharedBlocks.size()) {
            guiGraphics.drawString(this.font, "\u00a7e\u9009\u4e2d: \u00a7f" + this.formatCoord(this.sharedBlocks.get(this.selectedIndex)), x, y, -1);
        } else {
            guiGraphics.drawString(this.font, "\u00a77\u70b9\u51fb\u5de6\u4fa7\u5217\u8868\u9009\u62e9\u65b9\u5757", x, y, -5592406);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.isInListArea(mouseX, mouseY)) {
            int row = this.getRowAt(mouseX, mouseY);
            this.selectedIndex = row >= 0 && row < this.sharedBlocks.size() ? row : -1;
            this.updateButtonStates();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (this.isInListArea(mouseX, mouseY)) {
            if (amount > 0.0) {
                --this.scrollOffset;
            } else if (amount < 0.0) {
                ++this.scrollOffset;
            }
            this.clampScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.onClose();
            return true;
        }
        if (keyCode == 264 && this.selectedIndex < this.sharedBlocks.size() - 1) {
            this.selectedIndex = this.selectedIndex < 0 ? 0 : ++this.selectedIndex;
            this.ensureVisible();
            this.updateButtonStates();
            return true;
        }
        if (keyCode == 265 && this.selectedIndex > 0) {
            --this.selectedIndex;
            this.ensureVisible();
            this.updateButtonStates();
            return true;
        }
        if ((keyCode == 261 || keyCode == 259) && this.selectedIndex >= 0) {
            this.removeSelected();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void removeSelected() {
        if (this.selectedIndex < 0 || this.selectedIndex >= this.sharedBlocks.size()) {
            return;
        }
        if (this.regionId == null) {
            return;
        }
        long blockPos = this.sharedBlocks.get(this.selectedIndex);
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.REMOVE_SHARED_BLOCK, "", 0, blockPos, 0L, this.regionId, null, 0, 0));
        this.sharedBlocks.remove(this.selectedIndex);
        this.selectedIndex = -1;
        this.clampScroll();
        this.updateButtonStates();
    }

    private void cycleSourceLayer() {
        if (this.regionId == null) {
            return;
        }
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.CYCLE_REGION_SOURCE_LAYER, "", 0, 0L, 0L, this.regionId, null, 0, 0));
        if (this.totalLayers > 0) {
            this.sourceLayer = (this.sourceLayer + 1) % this.totalLayers;
        }
    }

    private String formatCoord(long posLong) {
        int x = (int)(posLong >> 38);
        int y = (int)(posLong << 26 >> 52);
        int z = (int)(posLong << 12 >> 12);
        return x + ", " + y + ", " + z;
    }

    private int getListHeight() {
        return this.height - 80;
    }

    private int getVisibleRows() {
        return this.getListHeight() / 12;
    }

    private boolean isInListArea(double mouseX, double mouseY) {
        return mouseX >= 10.0 && mouseX < 210.0 && mouseY >= 30.0 && mouseY < (double)(30 + this.getListHeight());
    }

    private int getRowAt(double mouseX, double mouseY) {
        if (!this.isInListArea(mouseX, mouseY)) {
            return -1;
        }
        int localRow = (int)((mouseY - 30.0) / 12.0);
        int absoluteRow = localRow + this.scrollOffset;
        if (absoluteRow < 0 || absoluteRow >= this.sharedBlocks.size()) {
            return -1;
        }
        return absoluteRow;
    }

    private void clampScroll() {
        int maxScroll = Math.max(0, this.sharedBlocks.size() - this.getVisibleRows());
        this.scrollOffset = Math.max(0, Math.min(this.scrollOffset, maxScroll));
    }

    private void ensureVisible() {
        int visibleRows = this.getVisibleRows();
        if (this.selectedIndex < this.scrollOffset) {
            this.scrollOffset = this.selectedIndex;
        } else if (this.selectedIndex >= this.scrollOffset + visibleRows) {
            this.scrollOffset = this.selectedIndex - visibleRows + 1;
        }
        this.clampScroll();
    }

    private void updateButtonStates() {
        if (this.removeButton != null) {
            this.removeButton.active = this.selectedIndex >= 0 && this.selectedIndex < this.sharedBlocks.size();
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

