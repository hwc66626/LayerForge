/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.network.chat.Component
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.layerforge.layerspace.client.screen;

import com.layerforge.layerspace.client.UIConstants;
import com.layerforge.layerspace.data.WorkflowNode;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.WorkflowActionPacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class WorkflowScreen
extends Screen {
    private CompoundTag layerData;
    private final List<DisplayNode> nodes = new ArrayList<DisplayNode>();
    private final List<DisplayConnection> connections = new ArrayList<DisplayConnection>();
    private double viewX = 0.0;
    private double viewY = 0.0;
    private double zoom = 1.0;
    private DisplayNode draggingNode = null;
    private double dragOffsetX;
    private double dragOffsetY;
    private boolean panning = false;
    private double panStartX;
    private double panStartY;
    private DisplayNode connectingFrom = null;
    private DisplayNode selectedNode = null;
    private final Map<UUID, DisplayNode> nodeMap = new HashMap<UUID, DisplayNode>();
    private EditBox searchField;
    private String searchQuery = "";
    private DisplayNode contextMenuNode = null;
    private int contextMenuX;
    private int contextMenuY;
    private final List<String> contextMenuItems = new ArrayList<String>();
    private int statSpaces = 0;
    private int statLayers = 0;
    private int statRegions = 0;
    private Button addSpaceBtn;
    private Button addLayerBtn;
    private Button deleteBtn;
    private Button closeBtn;
    private Button minimizeBtn;
    private EditBox nameField;
    private DisplayNode renamingNode = null;
    private boolean minimized = false;
    private Button lockAllBtn;
    private Button unlockAllBtn;
    private Button disableAllRegionsBtn;
    private Button enableAllRegionsBtn;
    private boolean matrixMode = false;
    private Button toggleMatrixBtn;
    private boolean moreActionsExpanded = false;
    private Button moreActionsBtn;
    private boolean helpExpanded = false;
    private Button manageBlocksBtn;
    private List<LayerInfo> layerInfos = new ArrayList<LayerInfo>();
    private List<RegionInfo> regionInfos = new ArrayList<RegionInfo>();

    public WorkflowScreen(CompoundTag data) {
        super((Component)Component.literal((String)"LayerForge \u7a7a\u95f4\u7ba1\u7406\u5668"));
        this.layerData = data;
    }

    protected void init() {
        this.parseData();
        if (this.minimized) {
            return;
        }
        int btnY = this.height - 30;
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\uff0b\u7a7a\u95f4"), b -> this.createSpace()).bounds(10, btnY, 60, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\uff0b\u5c42"), b -> this.createLayer()).bounds(74, btnY, 50, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u5220\u9664"), b -> this.deleteSelected()).bounds(128, btnY, 50, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u5173\u95ed"), b -> this.onClose()).bounds(182, btnY, 50, 20).build());
        this.lockAllBtn = Button.builder((Component)Component.literal((String)"\u5168\u9501"), b -> this.batchLock(true)).bounds(this.width - 424, btnY, 45, 20).build();
        this.unlockAllBtn = Button.builder((Component)Component.literal((String)"\u5168\u89e3\u9501"), b -> this.batchLock(false)).bounds(this.width - 375, btnY, 55, 20).build();
        this.enableAllRegionsBtn = Button.builder((Component)Component.literal((String)"\u5168\u5171\u4eab"), b -> this.batchRegions(true)).bounds(this.width - 316, btnY, 55, 20).build();
        this.disableAllRegionsBtn = Button.builder((Component)Component.literal((String)"\u7981\u5171\u4eab"), b -> this.batchRegions(false)).bounds(this.width - 257, btnY, 55, 20).build();
        this.toggleMatrixBtn = Button.builder((Component)Component.literal((String)"\u5171\u4eab\u77e9\u9635"), b -> {
            this.matrixMode = !this.matrixMode;
        }).bounds(this.width - 198, btnY, 70, 20).build();
        this.minimizeBtn = Button.builder((Component)Component.literal((String)"\u6700\u5c0f\u5316"), b -> {
            this.minimized = true;
            this.rebuildWidgets();
        }).bounds(this.width - 124, btnY, 50, 20).build();
        this.lockAllBtn.visible = this.moreActionsExpanded;
        this.unlockAllBtn.visible = this.moreActionsExpanded;
        this.enableAllRegionsBtn.visible = this.moreActionsExpanded;
        this.disableAllRegionsBtn.visible = this.moreActionsExpanded;
        this.toggleMatrixBtn.visible = this.moreActionsExpanded;
        this.minimizeBtn.visible = this.moreActionsExpanded;
        this.addRenderableWidget(this.lockAllBtn);
        this.addRenderableWidget(this.unlockAllBtn);
        this.addRenderableWidget(this.enableAllRegionsBtn);
        this.addRenderableWidget(this.disableAllRegionsBtn);
        this.addRenderableWidget(this.toggleMatrixBtn);
        this.addRenderableWidget(this.minimizeBtn);
        this.moreActionsBtn = Button.builder((Component)Component.literal((String)(this.moreActionsExpanded ? "\u6536\u8d77" : "\u66f4\u591a")), b -> this.toggleMoreActions()).bounds(this.width - 70, btnY, 60, 20).build();
        this.addRenderableWidget(this.moreActionsBtn);
        this.searchField = new EditBox(this.font, this.width - 180, 10, 100, 14, (Component)Component.literal((String)"\u641c\u7d22"));
        this.searchField.setMaxLength(32);
        this.searchField.setResponder(text -> {
            this.searchQuery = text.toLowerCase();
        });
        this.searchField.setHint((Component)Component.literal((String)"\u00a77\u641c\u7d22..."));
        this.addRenderableWidget(this.searchField);
        this.nameField = new EditBox(this.font, this.width - 162, 222, 144, 14, (Component)Component.literal((String)"\u540d\u79f0"));
        this.nameField.setMaxLength(32);
        this.nameField.setEditable(false);
        this.nameField.setHint((Component)Component.literal((String)"\u00a77\u8f93\u5165\u65b0\u540d\u79f0\u56de\u8f66..."));
        this.nameField.setResponder(text -> {});
        this.addRenderableWidget(this.nameField);
        this.manageBlocksBtn = Button.builder((Component)Component.literal((String)"\u7ba1\u7406\u65b9\u5757"), b -> this.openSharedBlockManager()).bounds(this.width - 162, 200, 80, 16).build();
        this.manageBlocksBtn.visible = false;
        this.addRenderableWidget(this.manageBlocksBtn);
    }

    private void parseData() {
        this.nodes.clear();
        this.connections.clear();
        this.nodeMap.clear();
        this.layerInfos.clear();
        this.regionInfos.clear();
        this.statSpaces = 0;
        this.statLayers = 0;
        this.statRegions = 0;
        ListTag spaceList = this.layerData.getList("spaces", 10);
        int spaceIndex = 0;
        for (int i = 0; i < spaceList.size(); ++i) {
            CompoundTag spaceTag = spaceList.getCompound(i);
            UUID spaceId = spaceTag.getUUID("id");
            String spaceName = spaceTag.getString("name");
            ++this.statSpaces;
            DisplayNode spaceNode = new DisplayNode(spaceId, WorkflowNode.NodeType.SPACE, spaceName, 50 + spaceIndex * 180, 50, -11890471);
            this.nodes.add(spaceNode);
            this.nodeMap.put(spaceId, spaceNode);
            ListTag layerList = spaceTag.getList("layers", 10);
            UUID activeLayerId = spaceTag.hasUUID("activeLayerId") ? spaceTag.getUUID("activeLayerId") : null;
            this.layerInfos.clear();
            for (int j = 0; j < layerList.size(); ++j) {
                CompoundTag layerTag = layerList.getCompound(j);
                UUID layerId = layerTag.getUUID("id");
                String layerName = layerTag.getString("name");
                int color = layerTag.getInt("color");
                boolean active = layerId.equals(activeLayerId);
                boolean locked = layerTag.getBoolean("locked");
                LayerInfo li = new LayerInfo();
                li.id = layerId;
                li.name = layerName;
                li.color = color;
                li.locked = locked;
                li.active = active;
                this.layerInfos.add(li);
                String label = layerName + (active ? " \u2605" : "") + (locked ? " \ud83d\udd12" : "");
                DisplayNode layerNode = new DisplayNode(layerId, WorkflowNode.NodeType.LAYER, label, 50 + spaceIndex * 180, 130 + j * 75, active ? -16711936 : (color != 0 ? color : -11483016));
                this.nodes.add(layerNode);
                this.nodeMap.put(layerId, layerNode);
                ++this.statLayers;
                this.connections.add(new DisplayConnection(spaceId, layerId));
            }
            ListTag regionList = spaceTag.getList("sharedRegions", 10);
            int totalLayersInSpace = layerList.size();
            for (int j = 0; j < regionList.size(); ++j) {
                CompoundTag regionTag = regionList.getCompound(j);
                UUID regionId = regionTag.getUUID("id");
                String regionName = regionTag.getString("name");
                long vol = 0L;
                if (regionTag.contains("pos1") && regionTag.contains("pos2")) {
                    long p1 = regionTag.getLong("pos1");
                    long p2 = regionTag.getLong("pos2");
                    int x1 = (int)(p1 >> 38);
                    int y1 = (int)(p1 << 26 >> 52);
                    int z1 = (int)(p1 << 12 >> 12);
                    int x2 = (int)(p2 >> 38);
                    int y2 = (int)(p2 << 26 >> 52);
                    int z2 = (int)(p2 << 12 >> 12);
                    vol = (long)(Math.abs(x1 - x2) + 1) * (long)(Math.abs(y1 - y2) + 1) * (long)(Math.abs(z1 - z2) + 1);
                }
                int srcLayer = regionTag.contains("sourceLayer") ? regionTag.getInt("sourceLayer") : 0;
                HashSet<Integer> tgtLayers = new HashSet<Integer>();
                if (regionTag.contains("targetLayers")) {
                    ListTag tgtList = regionTag.getList("targetLayers", 3);
                    for (int k = 0; k < tgtList.size(); ++k) {
                        tgtLayers.add(tgtList.getInt(k));
                    }
                }
                RegionInfo ri = new RegionInfo();
                ri.id = regionId;
                ri.name = regionName;
                ri.sourceLayer = srcLayer;
                ri.targetLayers = tgtLayers;
                ri.volume = vol;
                this.regionInfos.add(ri);
                String layerInfo = tgtLayers.isEmpty() ? "\u5168\u5c42" : srcLayer + "\u2192" + ((Object)tgtLayers).toString();
                DisplayNode regionNode = new DisplayNode(regionId, WorkflowNode.NodeType.SHARED_REGION, regionName + " [" + layerInfo + "]", 280 + spaceIndex * 100, 130 + j * 75, -10496);
                regionNode.sourceLayer = srcLayer;
                regionNode.targetLayers = tgtLayers;
                regionNode.totalLayers = totalLayersInSpace;
                this.nodes.add(regionNode);
                this.nodeMap.put(regionId, regionNode);
                ++this.statRegions;
                this.connections.add(new DisplayConnection(regionId, spaceId));
            }
            ++spaceIndex;
        }
    }

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.minimized) {
            this.renderMinimized(guiGraphics, mouseX, mouseY);
            return;
        }
        this.renderBackground(guiGraphics);
        if (this.matrixMode) {
            this.renderMatrix(guiGraphics, mouseX, mouseY);
        } else {
            this.renderGraphView(guiGraphics, mouseX, mouseY);
        }
        guiGraphics.fill(0, this.height - 35, this.width, this.height, -301989888);
        guiGraphics.fill(0, this.height - 35, this.width, this.height - 34, -11890471);
        guiGraphics.drawString(this.font, "\u00a7l\u00a7nLayerForge \u7a7a\u95f4\u7ba1\u7406\u5668", 10, 10, -1);
        if (this.selectedNode != null && !this.matrixMode) {
            this.renderPropertiesPanel(guiGraphics, this.selectedNode);
            if (this.manageBlocksBtn != null) {
                this.manageBlocksBtn.visible = this.selectedNode.type == WorkflowNode.NodeType.SHARED_REGION;
            }
        } else if (this.manageBlocksBtn != null) {
            this.manageBlocksBtn.visible = false;
        }
        if (!this.matrixMode) {
            this.renderCompactHelp(guiGraphics);
        }
        this.renderStatsPanel(guiGraphics);
        if (this.contextMenuNode != null) {
            this.renderContextMenu(guiGraphics, mouseX, mouseY);
        }
        if (this.nodes.isEmpty() && !this.matrixMode) {
            guiGraphics.drawCenteredString(this.font, "\u70b9\u51fb\u5e95\u90e8\u300c\uff0b\u7a7a\u95f4\u300d\u5f00\u59cb\u521b\u5efa", this.width / 2, this.height / 2 - 20, -7629666);
        }
        this.nameField.visible = this.selectedNode != null && !this.matrixMode;
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderMinimized(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int barW = 320;
        int barH = 24;
        int barX = (this.width - barW) / 2;
        int barY = 4;
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, -434758878);
        guiGraphics.renderOutline(barX, barY, barW, barH, -11890471);
        guiGraphics.drawString(this.font, "\u00a7lLF", barX + 6, barY + 8, -1);
        guiGraphics.drawString(this.font, "\u00a77\u7a7a\u95f4:" + this.statSpaces + " \u5c42:" + this.statLayers + " \u533a:" + this.statRegions, barX + 24, barY + 8, -1643021);
        int btnX = barX + barW - 60;
        boolean hover = mouseX >= btnX && mouseX < btnX + 50 && mouseY >= barY + 2 && mouseY < barY + 20;
        guiGraphics.fill(btnX, barY + 2, btnX + 50, barY + 20, hover ? -584439234 : -434758878);
        guiGraphics.drawCenteredString(this.font, "\u5c55\u5f00 \u25a1", btnX + 25, barY + 8, -1);
        int closeX = barX + barW - 20;
        boolean hoverClose = mouseX >= closeX && mouseX < closeX + 16 && mouseY >= barY + 2 && mouseY < barY + 20;
        guiGraphics.fill(closeX, barY + 2, closeX + 16, barY + 20, hoverClose ? -584439234 : -434758878);
        guiGraphics.drawCenteredString(this.font, "\u2715", closeX + 8, barY + 8, -65536);
    }

    private void renderGraphView(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        this.renderGrid(guiGraphics);
        for (DisplayConnection conn : this.connections) {
            DisplayNode from = this.nodeMap.get(conn.fromId);
            DisplayNode to = this.nodeMap.get(conn.toId);
            if (from == null || to == null) continue;
            this.renderConnection(guiGraphics, from, to, -7829368);
        }
        if (this.connectingFrom != null) {
            this.renderDragConnection(guiGraphics, this.connectingFrom, mouseX, mouseY);
        }
        for (DisplayNode node : this.nodes) {
            boolean matchSearch = this.searchQuery.isEmpty() || node.label.toLowerCase().contains(this.searchQuery);
            if (!matchSearch) continue;
            this.renderNode(guiGraphics, node, node == this.selectedNode, mouseX, mouseY);
        }
    }

    private void renderMatrix(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int matrixX = 120;
        int matrixY = 40;
        int cellW = 60;
        int cellH = 24;
        guiGraphics.drawCenteredString(this.font, "\u00a7l\u00a7n\u5c42\u95f4\u5171\u4eab\u77e9\u9635", this.width / 2, matrixY - 18, -1);
        guiGraphics.drawString(this.font, "\u00a77\u6a2a=\u6e90\u5c42 \u2192 \u7eb5=\u76ee\u6807\u5c42 | \u7eff=\u5171\u4eab \u7ea2=\u65e0", matrixX, matrixY - 18, -7629666);
        int n = this.layerInfos.size();
        if (n == 0) {
            guiGraphics.drawCenteredString(this.font, "\u6ca1\u6709\u5c42\u53ef\u663e\u793a", this.width / 2, matrixY + 40, -65536);
            return;
        }
        for (int col = 0; col < n; ++col) {
            int cx = matrixX + col * cellW;
            guiGraphics.fill(cx, matrixY, cx + cellW, matrixY + cellH, this.layerInfos.get((int)col).color | 0xFF000000);
            guiGraphics.drawCenteredString(this.font, "L" + col, cx + cellW / 2, matrixY + 8, -1);
        }
        for (int row = 0; row < n; ++row) {
            int ry = matrixY + (row + 1) * cellH;
            guiGraphics.fill(matrixX - cellW, ry, matrixX, ry + cellH, this.layerInfos.get((int)row).color | 0xFF000000);
            guiGraphics.drawCenteredString(this.font, "L" + row, matrixX - cellW / 2, ry + 8, -1);
            for (int col = 0; col < n; ++col) {
                int cx = matrixX + col * cellW;
                boolean isShared = this.isSharedBetween(col, row);
                int cellColor = isShared ? -2147432448 : -2134900736;
                guiGraphics.fill(cx, ry, cx + cellW, ry + cellH, cellColor);
                guiGraphics.renderOutline(cx, ry, cellW, cellH, -13617603);
                guiGraphics.drawCenteredString(this.font, isShared ? "\u2713" : "\u2717", cx + cellW / 2, ry + 8, isShared ? -1 : -7629666);
            }
        }
        int legendY = matrixY + (n + 2) * cellH + 10;
        for (int i = 0; i < n; ++i) {
            int lx = matrixX + i % 4 * 120;
            int ly = legendY + i / 4 * 14;
            guiGraphics.fill(lx, ly + 2, lx + 8, ly + 10, this.layerInfos.get((int)i).color | 0xFF000000);
            Object name = this.layerInfos.get((int)i).name;
            if (((String)name).length() > 10) {
                name = ((String)name).substring(0, 9) + "\u2026";
            }
            guiGraphics.drawString(this.font, "L" + i + ": " + (String)name, lx + 12, ly + 3, -1643021);
        }
        int listY = legendY + (n + 3) / 4 * 14 + 10;
        guiGraphics.drawString(this.font, "\u00a7n\u5171\u4eab\u533a\u57df\u8be6\u60c5:", matrixX, listY, -1);
        for (int i = 0; i < this.regionInfos.size() && i < 10; ++i) {
            RegionInfo ri = this.regionInfos.get(i);
            String tgt = ri.targetLayers.isEmpty() ? "\u5168\u5c42" : ri.targetLayers.toString();
            guiGraphics.drawString(this.font, "\u00a7b" + ri.name + " \u00a77[\u6e90L" + ri.sourceLayer + "\u2192" + tgt + "] \u00a7f(" + ri.volume + ")", matrixX + 8, listY + 14 + i * 12, -1643021);
        }
    }

    private boolean isSharedBetween(int source, int target) {
        for (RegionInfo ri : this.regionInfos) {
            if (ri.sourceLayer != source || !ri.targetLayers.isEmpty() && !ri.targetLayers.contains(target)) continue;
            return true;
        }
        return false;
    }

    private void renderGrid(GuiGraphics guiGraphics) {
        int gridSize = (int)(20.0 * this.zoom);
        if (gridSize < 4) {
            return;
        }
        int offsetX = (int)(this.viewX % (double)gridSize);
        int offsetY = (int)(this.viewY % (double)gridSize);
        for (int x = offsetX; x < this.width; x += gridSize) {
            guiGraphics.fill(x, 0, x + 1, this.height, -15066578);
        }
        for (int y = offsetY; y < this.height; y += gridSize) {
            guiGraphics.fill(0, y, this.width, y + 1, -15066578);
        }
    }

    private void renderNode(GuiGraphics guiGraphics, DisplayNode node, boolean selected, int mouseX, int mouseY) {
        int x = (int)(((double)node.x + this.viewX) * this.zoom);
        int y = (int)(((double)node.y + this.viewY) * this.zoom);
        int w = (int)(140.0 * this.zoom);
        int h = (int)(60.0 * this.zoom);
        int bgAlpha = this.isHovered(node, mouseX, mouseY) ? -584439234 : -434758878;
        guiGraphics.fill(x, y, x + w, y + h, bgAlpha);
        int headerColor = node.color & 0xFFFFFF | 0xFF000000;
        guiGraphics.fill(x, y, x + w, y + (int)(18.0 * this.zoom), headerColor);
        int borderColor = selected ? -256 : (this.isHovered(node, mouseX, mouseY) ? -10967297 : -13617603);
        guiGraphics.renderOutline(x, y, w, h, borderColor);
        if (selected) {
            guiGraphics.renderOutline(x - 1, y - 1, w + 2, h + 2, -256);
        }
        String icon = switch (node.type) {
            default -> throw new IncompatibleClassChangeError();
            case SPACE -> "\u25c6";
            case LAYER -> "\u25a3";
            case SHARED_REGION -> "\u2605";
            case GLUE_GROUP -> "\u25c9";
            case INPUT -> "\u2192";
            case OUTPUT -> "\u2190";
        };
        guiGraphics.drawString(this.font, icon + " " + this.truncate(node.label, 16), x + 4, y + 5, -1);
        int portY = y + h / 2;
        guiGraphics.fill(x - 3, portY - 3, x + 3, portY + 3, -7629666);
        guiGraphics.fill(x + w - 3, portY - 3, x + w + 3, portY + 3, -7629666);
        String detail = switch (node.type) {
            default -> throw new IncompatibleClassChangeError();
            case SPACE -> "\u7a7a\u95f4";
            case LAYER -> "\u5c42";
            case SHARED_REGION -> "\u5171\u4eab\u533a\u57df";
            case GLUE_GROUP -> "\u80f6\u6c34\u7ec4";
            case INPUT -> "\u8f93\u5165";
            case OUTPUT -> "\u8f93\u51fa";
        };
        guiGraphics.drawString(this.font, detail, x + 4, y + (int)(18.0 * this.zoom) + 4, -1643021);
        guiGraphics.drawString(this.font, "\u00a77" + node.id.toString().substring(0, 8), x + 4, y + h - 12, -7629666);
    }

    private void renderConnection(GuiGraphics guiGraphics, DisplayNode from, DisplayNode to, int color) {
        int x1 = (int)(((double)(from.x + 140) + this.viewX) * this.zoom);
        int y1 = (int)(((double)(from.y + 30) + this.viewY) * this.zoom);
        int x2 = (int)(((double)to.x + this.viewX) * this.zoom);
        int y2 = (int)(((double)(to.y + 30) + this.viewY) * this.zoom);
        this.drawBezierLine(guiGraphics, x1, y1, x2, y2, color);
    }

    private void renderDragConnection(GuiGraphics guiGraphics, DisplayNode from, int mouseX, int mouseY) {
        int x1 = (int)(((double)(from.x + 140) + this.viewX) * this.zoom);
        int y1 = (int)(((double)(from.y + 30) + this.viewY) * this.zoom);
        this.drawBezierLine(guiGraphics, x1, y1, mouseX, mouseY, -10496);
    }

    private void drawBezierLine(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1);
        int cp1x = x1 + dx / 2;
        int cp1y = y1;
        int cp2x = x2 - dx / 2;
        int cp2y = y2;
        int segments = Math.max(10, dx / 10);
        int prevX = x1;
        int prevY = y1;
        for (int i = 1; i <= segments; ++i) {
            float t = (float)i / (float)segments;
            float mt = 1.0f - t;
            int px = (int)(mt * mt * mt * (float)x1 + 3.0f * mt * mt * t * (float)cp1x + 3.0f * mt * t * t * (float)cp2x + t * t * t * (float)x2);
            int py = (int)(mt * mt * mt * (float)y1 + 3.0f * mt * mt * t * (float)cp1y + 3.0f * mt * t * t * (float)cp2y + t * t * t * (float)y2);
            this.drawLine(guiGraphics, prevX, prevY, px, py, color);
            prevX = px;
            prevY = py;
        }
    }

    private void drawLine(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2, int color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) {
            return;
        }
        for (int i = 0; i <= steps; ++i) {
            int x = x1 + dx * i / steps;
            int y = y1 + dy * i / steps;
            guiGraphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    private void renderStatsPanel(GuiGraphics guiGraphics) {
        int panelX = this.width - 110;
        int panelY = 30;
        int panelW = 100;
        int panelH = 50;
        guiGraphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, -434758878);
        guiGraphics.renderOutline(panelX, panelY, panelW, panelH, -13617603);
        guiGraphics.drawString(this.font, "\u00a7n\u00a7l\u7edf\u8ba1", panelX + 6, panelY + 4, -1);
        guiGraphics.drawString(this.font, "\u00a7b\u7a7a\u95f4: \u00a7f" + this.statSpaces + " \u00a7b\u5c42: \u00a7f" + this.statLayers, panelX + 6, panelY + 18, -1643021);
        guiGraphics.drawString(this.font, "\u00a76\u5171\u4eab\u533a: \u00a7f" + this.statRegions, panelX + 6, panelY + 30, -1643021);
    }

    private void renderContextMenu(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int menuW = 130;
        int menuH = this.contextMenuItems.size() * 14 + 4;
        int menuX = this.contextMenuX;
        int menuY = this.contextMenuY;
        if (menuX + menuW > this.width) {
            menuX = this.width - menuW - 4;
        }
        if (menuY + menuH > this.height) {
            menuY = this.height - menuH - 4;
        }
        guiGraphics.fill(menuX, menuY, menuX + menuW, menuY + menuH, -434758878);
        guiGraphics.renderOutline(menuX, menuY, menuW, menuH, -13617603);
        for (int i = 0; i < this.contextMenuItems.size(); ++i) {
            int itemY = menuY + 2 + i * 14;
            String item = this.contextMenuItems.get(i);
            if (mouseX >= menuX && mouseX < menuX + menuW && mouseY >= itemY && mouseY < itemY + 14) {
                guiGraphics.fill(menuX + 1, itemY, menuX + menuW - 1, itemY + 14, -584439234);
            }
            guiGraphics.drawString(this.font, item, menuX + 6, itemY + 2, -1643021);
        }
    }

    private void renderPropertiesPanel(GuiGraphics guiGraphics, DisplayNode node) {
        int panelX = this.width - 170;
        int panelY = 90;
        int panelW = 160;
        int panelH = 140;
        guiGraphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, -434758878);
        guiGraphics.renderOutline(panelX, panelY, panelW, panelH, -11890471);
        guiGraphics.drawString(this.font, "\u00a7n\u5c5e\u6027", panelX + 8, panelY + 4, -1);
        guiGraphics.drawString(this.font, "\u00a77\u7c7b\u578b: " + node.type.name(), panelX + 8, panelY + 20, -1643021);
        guiGraphics.drawString(this.font, "\u00a77\u540d\u79f0: " + this.truncate(node.label, 16), panelX + 8, panelY + 32, -1643021);
        guiGraphics.drawString(this.font, "\u00a77ID: " + node.id.toString().substring(0, 8), panelX + 8, panelY + 44, -7629666);
        if (node.type == WorkflowNode.NodeType.SHARED_REGION) {
            String tgtInfo;
            String srcInfo = "\u00a7b\u6e90\u5c42: \u00a7f" + node.sourceLayer;
            if (node.targetLayers.isEmpty()) {
                tgtInfo = "\u00a7a\u76ee\u6807: \u00a7f\u5168\u5c42\u5171\u4eab";
            } else {
                StringBuilder sb = new StringBuilder("\u00a7a\u76ee\u6807: \u00a7f");
                boolean first = true;
                for (int i = 0; i < node.totalLayers; ++i) {
                    if (!node.targetLayers.contains(i)) continue;
                    if (!first) {
                        sb.append(",");
                    }
                    sb.append(i);
                    first = false;
                }
                tgtInfo = sb.toString();
            }
            guiGraphics.drawString(this.font, srcInfo, panelX + 8, panelY + 58, -1643021);
            guiGraphics.drawString(this.font, tgtInfo, panelX + 8, panelY + 70, -1643021);
            guiGraphics.drawString(this.font, "\u00a77\u53f3\u952e\u2192\u914d\u7f6e\u5c42\u95f4\u5171\u4eab", panelX + 8, panelY + 84, -7629666);
            guiGraphics.drawString(this.font, "\u00a77D=\u5220\u9664 \u53f3\u952e=\u83dc\u5355", panelX + 8, panelY + 98, -7629666);
        } else if (node.type == WorkflowNode.NodeType.LAYER) {
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("\u53f3\u952e", "\u8bbe\u4e3a\u6d3b\u52a8\u5c42/\u83dc\u5355"), panelX + 8, panelY + 58, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("D", "\u5220\u9664"), panelX + 8, panelY + 72, -1643021);
            guiGraphics.drawString(this.font, "\u00a77\u53cc\u51fb=\u91cd\u547d\u540d", panelX + 8, panelY + 86, -7629666);
        } else {
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("\u62d6\u52a8", "\u79fb\u52a8"), panelX + 8, panelY + 58, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("\u53f3\u952e", "\u83dc\u5355"), panelX + 8, panelY + 72, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("D", "\u5220\u9664"), panelX + 8, panelY + 86, -1643021);
        }
    }

    private void renderCompactHelp(GuiGraphics guiGraphics) {
        int panelX = 10;
        int panelW = 180;
        int panelH = this.helpExpanded ? 82 : 20;
        int panelY = this.height - 35 - panelH - 3;
        guiGraphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, -434758878);
        guiGraphics.renderOutline(panelX, panelY, panelW, panelH, -11890471);
        int qX = panelX + panelW - 16;
        int qY = panelY + 2;
        guiGraphics.fill(qX, qY, qX + 14, qY + 14, -584439234);
        guiGraphics.drawCenteredString(this.font, "?", qX + 7, qY + 3, -1);
        if (this.helpExpanded) {
            guiGraphics.drawString(this.font, "\u00a7n\u00a7l\u5feb\u6377\u952e", panelX + 6, panelY + 4, -1);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("K", "\u5f00/\u5173\u6b64\u754c\u9762"), panelX + 6, panelY + 20, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("G", "\u9009\u62e9\u6a21\u5f0f(\u9009\u5750\u6807)"), panelX + 6, panelY + 32, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("B/V", "\u80f6\u6c34\u6a21\u5f0f/\u5b8c\u6210"), panelX + 6, panelY + 44, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("[/]", "\u4e0a/\u4e0b\u4e00\u5c42"), panelX + 6, panelY + 56, -1643021);
            guiGraphics.drawString(this.font, UIConstants.formatKeyHint("P/J", "\u98de\u884c/\u9501\u5b9a"), panelX + 100, panelY + 56, -1643021);
            guiGraphics.drawString(this.font, "\u00a77\u6eda\u8f6e=\u7f29\u653e \u4e2d\u952e=\u5e73\u79fb", panelX + 6, panelY + 68, -7629666);
        } else {
            guiGraphics.drawString(this.font, "\u00a7bG:\u9009\u62e9 B:\u80f6\u6c34 K:\u7ba1\u7406", panelX + 6, panelY + 6, -1643021);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.minimized) {
            int barW = 320;
            int barX = (this.width - barW) / 2;
            int barY = 4;
            int btnX = barX + barW - 60;
            int closeX = barX + barW - 20;
            if (mouseX >= (double)btnX && mouseX < (double)(btnX + 50) && mouseY >= (double)(barY + 2) && mouseY < (double)(barY + 20)) {
                this.minimized = false;
                this.rebuildWidgets();
                return true;
            }
            if (mouseX >= (double)closeX && mouseX < (double)(closeX + 16) && mouseY >= (double)(barY + 2) && mouseY < (double)(barY + 20)) {
                this.onClose();
                return true;
            }
            return true;
        }
        if (this.matrixMode && button == 0) {
            return this.handleMatrixClick(mouseX, mouseY);
        }
        if (this.contextMenuNode != null && button == 0) {
            int menuW = 130;
            int menuH = this.contextMenuItems.size() * 14 + 4;
            int menuX = this.contextMenuX;
            int menuY = this.contextMenuY;
            if (menuX + menuW > this.width) {
                menuX = this.width - menuW - 4;
            }
            if (menuY + menuH > this.height) {
                menuY = this.height - menuH - 4;
            }
            if (mouseX >= (double)menuX && mouseX < (double)(menuX + menuW) && mouseY >= (double)menuY && mouseY < (double)(menuY + menuH)) {
                int index = (int)((mouseY - (double)menuY - 2.0) / 14.0);
                if (index >= 0 && index < this.contextMenuItems.size()) {
                    this.handleContextMenuClick(index);
                }
                return true;
            }
            this.contextMenuNode = null;
            return true;
        }
        if (!this.matrixMode) {
            int hpW = 180;
            int hpH = this.helpExpanded ? 82 : 20;
            int hpX = 10;
            int hpY = this.height - 35 - hpH - 3;
            if (mouseX >= (double)hpX && mouseX < (double)(hpX + hpW) && mouseY >= (double)hpY && mouseY < (double)(hpY + hpH)) {
                if (button == 0) {
                    int qX = hpX + hpW - 16;
                    int qY = hpY + 2;
                    if (mouseX >= (double)qX && mouseX < (double)(qX + 14) && mouseY >= (double)qY && mouseY < (double)(qY + 14)) {
                        this.helpExpanded = !this.helpExpanded;
                    }
                }
                return true;
            }
        }
        if (mouseY > (double)(this.height - 35)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (this.selectedNode != null && mouseX > (double)(this.width - 170) && mouseY > 30.0 && mouseY < 230.0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (mouseX > (double)(this.width - 110) && mouseY > 30.0 && mouseY < 80.0) {
            return true;
        }
        if (button == 0) {
            DisplayNode clicked = this.getNodeAt(mouseX, mouseY);
            if (clicked != null) {
                if (this.isOutputPortClicked(clicked, mouseX, mouseY)) {
                    this.connectingFrom = clicked;
                    return true;
                }
                this.selectedNode = clicked;
                this.draggingNode = clicked;
                double nodeScreenX = ((double)clicked.x + this.viewX) * this.zoom;
                double nodeScreenY = ((double)clicked.y + this.viewY) * this.zoom;
                this.dragOffsetX = mouseX - nodeScreenX;
                this.dragOffsetY = mouseY - nodeScreenY;
                return true;
            }
            this.selectedNode = null;
            this.panning = true;
            this.panStartX = mouseX - this.viewX;
            this.panStartY = mouseY - this.viewY;
            return true;
        }
        if (button == 1) {
            DisplayNode clicked;
            if (this.connectingFrom != null && (clicked = this.getNodeAt(mouseX, mouseY)) != null && clicked != this.connectingFrom) {
                this.connections.add(new DisplayConnection(this.connectingFrom.id, clicked.id));
                this.connectingFrom = null;
                return true;
            }
            DisplayNode clicked2 = this.getNodeAt(mouseX, mouseY);
            if (clicked2 != null) {
                this.selectedNode = clicked2;
                this.openContextMenu(clicked2, (int)mouseX, (int)mouseY);
            } else {
                this.contextMenuNode = null;
            }
            this.connectingFrom = null;
            return true;
        }
        if (button == 2) {
            this.panning = true;
            this.panStartX = mouseX - this.viewX;
            this.panStartY = mouseY - this.viewY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleMatrixClick(double mouseX, double mouseY) {
        int matrixX = 120;
        int matrixY = 40;
        int cellW = 60;
        int cellH = 24;
        int n = this.layerInfos.size();
        if (n == 0) {
            return true;
        }
        for (int row = 0; row < n; ++row) {
            for (int col = 0; col < n; ++col) {
                int cx = matrixX + col * cellW;
                int cy = matrixY + (row + 1) * cellH;
                if (!(mouseX >= (double)cx) || !(mouseX < (double)(cx + cellW)) || !(mouseY >= (double)cy) || !(mouseY < (double)(cy + cellH))) continue;
                this.toggleMatrixCell(col, row);
                return true;
            }
        }
        return true;
    }

    private void toggleMatrixCell(int sourceLayer, int targetLayer) {
        if (sourceLayer == targetLayer) {
            return;
        }
        for (RegionInfo ri : this.regionInfos) {
            if (ri.sourceLayer != sourceLayer) continue;
            HashSet<Integer> targets = new HashSet<Integer>(ri.targetLayers);
            if (targets.contains(targetLayer)) {
                targets.remove(targetLayer);
            } else {
                targets.add(targetLayer);
            }
            String targetStr = targets.stream().sorted().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
            NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.CONFIGURE_REGION_LAYERS, targetStr, sourceLayer, 0L, 0L, ri.id, null, 0, 0));
            return;
        }
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.draggingNode != null) {
            this.draggingNode.x = (int)((mouseX - this.dragOffsetX) / this.zoom - this.viewX);
            this.draggingNode.y = (int)((mouseY - this.dragOffsetY) / this.zoom - this.viewY);
            return true;
        }
        if (this.panning) {
            this.viewX = mouseX - this.panStartX;
            this.viewY = mouseY - this.panStartY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.draggingNode = null;
        this.panning = false;
        if (this.connectingFrom != null && button == 0) {
            DisplayNode target = this.getNodeAt(mouseX, mouseY);
            if (target != null && target != this.connectingFrom) {
                this.connections.add(new DisplayConnection(this.connectingFrom.id, target.id));
            }
            this.connectingFrom = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (this.matrixMode) {
            return true;
        }
        double oldZoom = this.zoom;
        this.zoom *= amount > 0.0 ? 1.1 : 0.9;
        this.zoom = Math.max(0.3, Math.min(3.0, this.zoom));
        double factor = this.zoom / oldZoom;
        this.viewX = mouseX - (mouseX - this.viewX) * factor;
        this.viewY = mouseY - (mouseY - this.viewY) * factor;
        return true;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 && this.renamingNode != null) {
            this.submitRename();
            return true;
        }
        if (keyCode == 256) {
            if (this.renamingNode != null) {
                this.cancelRename();
                return true;
            }
            if (this.contextMenuNode != null) {
                this.contextMenuNode = null;
                return true;
            }
            this.onClose();
            return true;
        }
        if (this.renamingNode != null) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == 68 && this.selectedNode != null) {
            this.deleteSelected();
        }
        if (keyCode == 77) {
            this.matrixMode = !this.matrixMode;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void rebuildWidgets() {
        super.rebuildWidgets();
    }

    private void toggleMoreActions() {
        boolean bl = this.moreActionsExpanded = !this.moreActionsExpanded;
        if (this.moreActionsBtn != null) {
            this.moreActionsBtn.setMessage((Component)Component.literal((String)(this.moreActionsExpanded ? "\u6536\u8d77" : "\u66f4\u591a")));
        }
        if (this.lockAllBtn != null) {
            this.lockAllBtn.visible = this.moreActionsExpanded;
        }
        if (this.unlockAllBtn != null) {
            this.unlockAllBtn.visible = this.moreActionsExpanded;
        }
        if (this.enableAllRegionsBtn != null) {
            this.enableAllRegionsBtn.visible = this.moreActionsExpanded;
        }
        if (this.disableAllRegionsBtn != null) {
            this.disableAllRegionsBtn.visible = this.moreActionsExpanded;
        }
        if (this.toggleMatrixBtn != null) {
            this.toggleMatrixBtn.visible = this.moreActionsExpanded;
        }
        if (this.minimizeBtn != null) {
            this.minimizeBtn.visible = this.moreActionsExpanded;
        }
    }

    private void batchLock(boolean lock) {
        for (LayerInfo li : this.layerInfos) {
            NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(lock ? WorkflowActionPacket.ActionType.LOCK_LAYER_BATCH : WorkflowActionPacket.ActionType.UNLOCK_LAYER_BATCH, "", 0, 0L, 0L, li.id, null, 0, 0));
        }
    }

    private void batchRegions(boolean enable) {
        for (RegionInfo ri : this.regionInfos) {
            NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(enable ? WorkflowActionPacket.ActionType.ENABLE_REGION_BATCH : WorkflowActionPacket.ActionType.DISABLE_REGION_BATCH, "", 0, 0L, 0L, ri.id, null, 0, 0));
        }
    }

    private DisplayNode getNodeAt(double mouseX, double mouseY) {
        for (DisplayNode node : this.nodes) {
            int x = (int)(((double)node.x + this.viewX) * this.zoom);
            int y = (int)(((double)node.y + this.viewY) * this.zoom);
            int w = (int)(140.0 * this.zoom);
            int h = (int)(60.0 * this.zoom);
            if (!(mouseX >= (double)x) || !(mouseX < (double)(x + w)) || !(mouseY >= (double)y) || !(mouseY < (double)(y + h))) continue;
            return node;
        }
        return null;
    }

    private boolean isOutputPortClicked(DisplayNode node, double mouseX, double mouseY) {
        int x = (int)(((double)node.x + this.viewX) * this.zoom);
        int y = (int)(((double)node.y + this.viewY) * this.zoom);
        int w = (int)(140.0 * this.zoom);
        int h = (int)(60.0 * this.zoom);
        int portY = y + h / 2;
        return mouseX >= (double)(x + w - 2) && mouseX <= (double)(x + w + 6) && mouseY >= (double)(portY - 5) && mouseY <= (double)(portY + 5);
    }

    private boolean isHovered(DisplayNode node, double mouseX, double mouseY) {
        return this.getNodeAt(mouseX, mouseY) == node;
    }

    private String truncate(String s, int max) {
        if (s.length() <= max) {
            return s;
        }
        return s.substring(0, max - 1) + "\u2026";
    }

    private void openContextMenu(DisplayNode node, int x, int y) {
        this.contextMenuNode = node;
        this.contextMenuX = x;
        this.contextMenuY = y;
        this.contextMenuItems.clear();
        switch (node.type) {
            case SPACE: {
                this.contextMenuItems.add("\u00a7b\u8bbe\u4e3a\u6d3b\u52a8\u7a7a\u95f4");
                this.contextMenuItems.add("\u00a7b\u6dfb\u52a0\u5c42");
                this.contextMenuItems.add("\u00a76\u91cd\u547d\u540d");
                this.contextMenuItems.add("\u00a7c\u5220\u9664\u7a7a\u95f4");
                break;
            }
            case LAYER: {
                this.contextMenuItems.add("\u00a7b\u8bbe\u4e3a\u6d3b\u52a8\u5c42");
                this.contextMenuItems.add("\u00a76\u91cd\u547d\u540d");
                this.contextMenuItems.add("\u00a7c\u5220\u9664\u5c42");
                break;
            }
            case SHARED_REGION: {
                this.contextMenuItems.add("\u00a7b\u6e90\u5c42: " + node.sourceLayer + " (\u70b9\u51fb\u5207\u6362)");
                for (int i = 0; i < node.totalLayers; ++i) {
                    boolean isOn = node.targetLayers.isEmpty() ? true : node.targetLayers.contains(i);
                    String mark = isOn ? "\u2713" : "\u2717";
                    String color = isOn ? "\u00a7a" : "\u00a77";
                    this.contextMenuItems.add(color + "\u76ee\u6807\u5c42" + i + ": " + mark);
                }
                this.contextMenuItems.add("\u00a7c\u5220\u9664\u533a\u57df");
                break;
            }
            case GLUE_GROUP: {
                this.contextMenuItems.add("\u00a7b\u67e5\u770b\u65b9\u5757\u5217\u8868");
                this.contextMenuItems.add("\u00a7c\u5220\u9664\u80f6\u6c34\u7ec4");
            }
        }
    }

    private void handleContextMenuClick(int index) {
        if (this.contextMenuNode == null || index >= this.contextMenuItems.size()) {
            return;
        }
        switch (this.contextMenuNode.type) {
            case SPACE: {
                switch (index) {
                    case 0: {
                        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.SET_ACTIVE_SPACE, "", 0, 0L, 0L, this.contextMenuNode.id, null, 0, 0));
                        break;
                    }
                    case 1: {
                        this.createLayer();
                        break;
                    }
                    case 2: {
                        this.startRename(this.contextMenuNode);
                        break;
                    }
                    case 3: {
                        this.selectedNode = this.contextMenuNode;
                        this.deleteSelected();
                    }
                }
                break;
            }
            case LAYER: {
                switch (index) {
                    case 0: {
                        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.SET_ACTIVE_LAYER, "", 0, 0L, 0L, this.contextMenuNode.id, null, 0, 0));
                        break;
                    }
                    case 1: {
                        this.startRename(this.contextMenuNode);
                        break;
                    }
                    case 2: {
                        this.selectedNode = this.contextMenuNode;
                        this.deleteSelected();
                    }
                }
                break;
            }
            case SHARED_REGION: {
                int totalLayers = this.contextMenuNode.totalLayers;
                int deleteIndex = totalLayers + 1;
                if (index == 0) {
                    NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.CYCLE_REGION_SOURCE_LAYER, "", 0, 0L, 0L, this.contextMenuNode.id, null, 0, 0));
                    break;
                }
                if (index >= 1 && index <= totalLayers) {
                    int layerToToggle = index - 1;
                    NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.TOGGLE_REGION_TARGET_LAYER, "", layerToToggle, 0L, 0L, this.contextMenuNode.id, null, 0, 0));
                    break;
                }
                if (index != deleteIndex) break;
                this.selectedNode = this.contextMenuNode;
                this.deleteSelected();
                break;
            }
            case GLUE_GROUP: {
                if (index != 1) break;
                this.selectedNode = this.contextMenuNode;
                this.deleteSelected();
            }
        }
        this.contextMenuNode = null;
    }

    private void createSpace() {
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.CREATE_SPACE, "\u65b0\u7a7a\u95f4 " + (this.nodes.size() + 1), 0, 0L, 0L, null, null, 0, 0));
    }

    private void createLayer() {
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.CREATE_LAYER, "\u65b0\u5c42 " + (this.nodes.size() + 1), -11483016, 0L, 0L, null, null, 0, 0));
    }

    private void deleteSelected() {
        if (this.selectedNode == null) {
            return;
        }
        switch (this.selectedNode.type) {
            case SPACE: {
                NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.DELETE_SPACE, "", 0, 0L, 0L, this.selectedNode.id, null, 0, 0));
                break;
            }
            case LAYER: {
                NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.DELETE_LAYER, "", 0, 0L, 0L, this.selectedNode.id, null, 0, 0));
                break;
            }
            case SHARED_REGION: {
                NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.DELETE_SHARED_REGION, "", 0, 0L, 0L, this.selectedNode.id, null, 0, 0));
            }
        }
        this.selectedNode = null;
    }

    private void openSharedBlockManager() {
        if (this.selectedNode == null || this.selectedNode.type != WorkflowNode.NodeType.SHARED_REGION) {
            return;
        }
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.OPEN_SHARED_BLOCK_MANAGER, "", 0, 0L, 0L, this.selectedNode.id, null, 0, 0));
    }

    private void startRename(DisplayNode node) {
        this.renamingNode = node;
        this.selectedNode = node;
        this.nameField.setEditable(true);
        this.nameField.setValue(node.label.replaceAll("[\u2605\ud83d\udd12].*$", "").trim());
        this.nameField.setFocused(true);
        this.setFocused((GuiEventListener)this.nameField);
    }

    private void submitRename() {
        if (this.renamingNode == null) {
            return;
        }
        String newName = this.nameField.getValue().trim();
        if (!newName.isEmpty()) {
            if (this.renamingNode.type == WorkflowNode.NodeType.SPACE) {
                NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.RENAME_SPACE, newName, 0, 0L, 0L, this.renamingNode.id, null, 0, 0));
            } else if (this.renamingNode.type == WorkflowNode.NodeType.LAYER) {
                NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(WorkflowActionPacket.ActionType.RENAME_LAYER, newName, 0, 0L, 0L, this.renamingNode.id, null, 0, 0));
            }
        }
        this.renamingNode = null;
        this.nameField.setEditable(false);
        this.nameField.setFocused(false);
        this.nameField.setValue("");
        this.setFocused(null);
    }

    private void cancelRename() {
        this.renamingNode = null;
        this.nameField.setEditable(false);
        this.nameField.setFocused(false);
        this.nameField.setValue("");
        this.setFocused(null);
    }

    public void updateData(CompoundTag data) {
        this.layerData = data;
        this.parseData();
    }

    public boolean isPauseScreen() {
        return false;
    }

    private static class DisplayNode {
        final UUID id;
        final WorkflowNode.NodeType type;
        String label;
        int x;
        int y;
        int color;
        int sourceLayer = 0;
        Set<Integer> targetLayers = new HashSet<Integer>();
        int totalLayers = 1;

        DisplayNode(UUID id, WorkflowNode.NodeType type, String label, int x, int y, int color) {
            this.id = id;
            this.type = type;
            this.label = label;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    private static class LayerInfo {
        UUID id;
        String name;
        int color;
        boolean locked;
        boolean active;

        private LayerInfo() {
        }
    }

    private static class DisplayConnection {
        final UUID fromId;
        final UUID toId;

        DisplayConnection(UUID fromId, UUID toId) {
            this.fromId = fromId;
            this.toId = toId;
        }
    }

    private static class RegionInfo {
        UUID id;
        String name;
        int sourceLayer;
        Set<Integer> targetLayers;
        long volume;

        private RegionInfo() {
        }
    }
}

