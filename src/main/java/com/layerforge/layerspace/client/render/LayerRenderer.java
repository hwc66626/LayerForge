/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 */
package com.layerforge.layerspace.client.render;

import com.layerforge.layerspace.client.ClientModeManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;

@OnlyIn(value=Dist.CLIENT)
public class LayerRenderer {
    private LayerRenderer() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        BlockPos pos1 = ClientModeManager.getSelectionPos1();
        BlockPos pos2 = ClientModeManager.getSelectionPos2();
        List<ClientModeManager.RegionRenderData> regions = ClientModeManager.getRegionRenderData();
        boolean isActive = ClientModeManager.isActive();
        if (pos1 == null && pos2 == null && (!isActive || regions.isEmpty())) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.getPosition();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        if (isActive && !regions.isEmpty()) {
            float r = 0.2901961f;
            float g = 0.54901963f;
            float b = 0.9137255f;
            for (ClientModeManager.RegionRenderData region : regions) {
                LevelRenderer.renderLineBox((PoseStack)poseStack, (VertexConsumer)lineConsumer, (double)region.getMinX(), (double)region.getMinY(), (double)region.getMinZ(), (double)((double)region.getMaxX() + 1.0), (double)((double)region.getMaxY() + 1.0), (double)((double)region.getMaxZ() + 1.0), (float)r, (float)g, (float)b, (float)0.6f);
            }
        }
        if (pos1 != null) {
            LevelRenderer.renderLineBox((PoseStack)poseStack, (VertexConsumer)lineConsumer, (double)pos1.getX(), (double)pos1.getY(), (double)pos1.getZ(), (double)((double)pos1.getX() + 1.0), (double)((double)pos1.getY() + 1.0), (double)((double)pos1.getZ() + 1.0), (float)1.0f, (float)0.3f, (float)0.3f, (float)1.0f);
        }
        if (pos2 != null) {
            LevelRenderer.renderLineBox((PoseStack)poseStack, (VertexConsumer)lineConsumer, (double)pos2.getX(), (double)pos2.getY(), (double)pos2.getZ(), (double)((double)pos2.getX() + 1.0), (double)((double)pos2.getY() + 1.0), (double)((double)pos2.getZ() + 1.0), (float)0.3f, (float)1.0f, (float)0.3f, (float)1.0f);
        }
        if (pos1 != null && pos2 != null) {
            double minX = Math.min(pos1.getX(), pos2.getX());
            double minY = Math.min(pos1.getY(), pos2.getY());
            double minZ = Math.min(pos1.getZ(), pos2.getZ());
            double maxX = (double)Math.max(pos1.getX(), pos2.getX()) + 1.0;
            double maxY = (double)Math.max(pos1.getY(), pos2.getY()) + 1.0;
            double maxZ = (double)Math.max(pos1.getZ(), pos2.getZ()) + 1.0;
            LevelRenderer.renderLineBox((PoseStack)poseStack, (VertexConsumer)lineConsumer, (double)minX, (double)minY, (double)minZ, (double)maxX, (double)maxY, (double)maxZ, (float)0.0f, (float)0.7f, (float)1.0f, (float)0.6f);
        }
        bufferSource.endBatch(RenderType.lines());
        poseStack.popPose();
    }
}

