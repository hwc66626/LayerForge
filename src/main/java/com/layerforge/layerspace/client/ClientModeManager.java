/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.layerforge.layerspace.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class ClientModeManager {
    private static InteractionMode currentMode = InteractionMode.NONE;
    private static BlockPos selectionPos1 = null;
    private static BlockPos selectionPos2 = null;
    private static int currentGlueGroupSize = 0;
    private static boolean hasActiveGlueGroup = false;
    private static String currentLayerName = "\u57fa\u7840\u5c42";
    private static int currentLayerColor = -11483016;
    private static int currentLayerIndex = 0;
    private static int totalLayers = 1;
    private static List<RegionRenderData> regionRenderData = new ArrayList<RegionRenderData>();

    private ClientModeManager() {
    }

    public static InteractionMode getMode() {
        return currentMode;
    }

    public static void setMode(InteractionMode mode) {
        currentMode = mode;
    }

    public static void toggleMode(InteractionMode mode) {
        if (currentMode == mode) {
            currentMode = InteractionMode.NONE;
            ClientModeManager.clearSelection();
        } else {
            currentMode = mode;
            if (mode != InteractionMode.SELECTION) {
                ClientModeManager.clearSelection();
            }
        }
    }

    public static boolean isActive() {
        return currentMode != InteractionMode.NONE;
    }

    public static BlockPos getSelectionPos1() {
        return selectionPos1;
    }

    public static BlockPos getSelectionPos2() {
        return selectionPos2;
    }

    public static void setSelectionPos1(BlockPos pos) {
        selectionPos1 = pos != null ? pos.immutable() : null;
    }

    public static void setSelectionPos2(BlockPos pos) {
        selectionPos2 = pos != null ? pos.immutable() : null;
    }

    public static boolean hasBothSelections() {
        return selectionPos1 != null && selectionPos2 != null;
    }

    public static void clearSelection() {
        selectionPos1 = null;
        selectionPos2 = null;
    }

    public static long getSelectionVolume() {
        if (selectionPos1 == null || selectionPos2 == null) {
            return 0L;
        }
        long dx = Math.abs((long)selectionPos1.getX() - (long)selectionPos2.getX()) + 1L;
        long dy = Math.abs((long)selectionPos1.getY() - (long)selectionPos2.getY()) + 1L;
        long dz = Math.abs((long)selectionPos1.getZ() - (long)selectionPos2.getZ()) + 1L;
        return dx * dy * dz;
    }

    public static String formatPos(BlockPos pos) {
        if (pos == null) {
            return "\u672a\u8bbe\u7f6e";
        }
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    public static int getCurrentGlueGroupSize() {
        return currentGlueGroupSize;
    }

    public static boolean hasActiveGlueGroup() {
        return hasActiveGlueGroup;
    }

    public static void setGlueGroupInfo(int size, boolean active) {
        currentGlueGroupSize = size;
        hasActiveGlueGroup = active;
    }

    public static String getCurrentLayerName() {
        return currentLayerName;
    }

    public static int getCurrentLayerColor() {
        return currentLayerColor;
    }

    public static int getCurrentLayerIndex() {
        return currentLayerIndex;
    }

    public static int getTotalLayers() {
        return totalLayers;
    }

    public static void updateLayerInfo(String name, int color, int index, int total) {
        currentLayerName = name;
        currentLayerColor = color;
        currentLayerIndex = index;
        totalLayers = total;
    }

    public static List<RegionRenderData> getRegionRenderData() {
        return regionRenderData;
    }

    public static void setRegionRenderData(List<RegionRenderData> data) {
        regionRenderData = data != null ? data : new ArrayList();
    }

    public static enum InteractionMode {
        NONE("\u6b63\u5e38\u6a21\u5f0f", -1),
        SELECTION("\u9009\u62e9\u6a21\u5f0f", -16733492),
        GLUE("\u80f6\u6c34\u6a21\u5f0f", -14592),
        REGION_EDIT("\u533a\u57df\u7f16\u8f91", -39424);

        private final String displayName;
        private final int color;

        private InteractionMode(String displayName, int color) {
            this.displayName = displayName;
            this.color = color;
        }

        public String getDisplayName() {
            return this.displayName;
        }

        public int getColor() {
            return this.color;
        }
    }

    public static class RegionRenderData {
        private final String name;
        private final int minX;
        private final int minY;
        private final int minZ;
        private final int maxX;
        private final int maxY;
        private final int maxZ;

        public RegionRenderData(String name, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            this.name = name;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
        }

        public String getName() {
            return this.name;
        }

        public int getMinX() {
            return this.minX;
        }

        public int getMinY() {
            return this.minY;
        }

        public int getMinZ() {
            return this.minZ;
        }

        public int getMaxX() {
            return this.maxX;
        }

        public int getMaxY() {
            return this.maxY;
        }

        public int getMaxZ() {
            return this.maxZ;
        }
    }
}

