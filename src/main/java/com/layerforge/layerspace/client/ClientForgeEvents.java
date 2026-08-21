/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.world.InteractionResult
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$LeftClickBlock
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickEmpty
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.layerforge.layerspace.client;

import com.layerforge.layerspace.client.ClientEvents;
import com.layerforge.layerspace.client.ClientModeManager;
import com.layerforge.layerspace.client.LayerHUD;
import com.layerforge.layerspace.client.UIConstants;
import com.layerforge.layerspace.client.render.LayerRenderer;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.network.WorkflowActionPacket;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(value=Dist.CLIENT)
@Mod.EventBusSubscriber(modid="layerforge", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public class ClientForgeEvents {
    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        int scanCode;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (mc.screen != null) {
            return;
        }
        if (event.getAction() != 1) {
            return;
        }
        int key = event.getKey();
        if (ClientEvents.OPEN_MENU.matches(key, scanCode = event.getScanCode())) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.OPEN_WORKFLOW, "", 0, 0L, 0L, null, null, 0, 0);
            return;
        }
        if (ClientEvents.TOGGLE_SELECTION.matches(key, scanCode)) {
            ClientModeManager.toggleMode(ClientModeManager.InteractionMode.SELECTION);
            player.displayClientMessage((Component)ClientForgeEvents.modeSwitchMessage(), true);
            return;
        }
        if (ClientEvents.TOGGLE_GLUE.matches(key, scanCode)) {
            ClientModeManager.toggleMode(ClientModeManager.InteractionMode.GLUE);
            player.displayClientMessage((Component)ClientForgeEvents.modeSwitchMessage(), true);
            return;
        }
        if (ClientEvents.FINISH_GLUE.matches(key, scanCode)) {
            if (ClientModeManager.getMode() == ClientModeManager.InteractionMode.GLUE) {
                ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.GLUE_FINISH_GROUP, "", 0, 0L, 0L, null, null, 0, 0);
                player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u80f6\u6c34\u7ec4\u5df2\u5b8c\u6210")), true);
            }
            return;
        }
        if (ClientEvents.NEXT_LAYER.matches(key, scanCode)) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.CYCLE_LAYER_NEXT, "", 0, 0L, 0L, null, null, 0, 0);
            return;
        }
        if (ClientEvents.PREV_LAYER.matches(key, scanCode)) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.CYCLE_LAYER_PREV, "", 0, 0L, 0L, null, null, 0, 0);
            return;
        }
        if (ClientEvents.CLEAR_SELECTION.matches(key, scanCode)) {
            if (ClientModeManager.getMode() == ClientModeManager.InteractionMode.SELECTION) {
                ClientModeManager.clearSelection();
                ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.CLEAR_SELECTION, "", 0, 0L, 0L, null, null, 0, 0);
                player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a77", "\u9009\u62e9\u5df2\u6e05\u9664")), true);
            }
            return;
        }
        if (ClientEvents.TOGGLE_FLIGHT.matches(key, scanCode)) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.TOGGLE_FLIGHT, "", 0, 0L, 0L, null, null, 0, 0);
            return;
        }
        if (ClientEvents.TOGGLE_LOCK.matches(key, scanCode)) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.TOGGLE_LAYER_LOCK, "", 0, 0L, 0L, null, null, 0, 0);
            return;
        }
        if (ClientEvents.TOGGLE_REGION_EDIT.matches(key, scanCode)) {
            ClientModeManager.toggleMode(ClientModeManager.InteractionMode.REGION_EDIT);
            player.displayClientMessage((Component)ClientForgeEvents.modeSwitchMessage(), true);
            return;
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ClientModeManager.InteractionMode mode = ClientModeManager.getMode();
        if (mode == ClientModeManager.InteractionMode.NONE) {
            return;
        }
        BlockPos pos = event.getPos();
        if (mode == ClientModeManager.InteractionMode.REGION_EDIT) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.REMOVE_SHARED_BLOCK, "", 0, pos.asLong(), 0L, null, null, 0, 0);
            mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7b", "\u5df2\u4ece\u5171\u4eab\u533a\u57df\u79fb\u9664\u65b9\u5757 [")).append((Component)Component.literal((String)(pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]"))), true);
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (mode == ClientModeManager.InteractionMode.SELECTION) {
            ClientModeManager.setSelectionPos1(pos);
            mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7b", "\u70b91:")).append((Component)Component.literal((String)ClientModeManager.formatPos(pos))), true);
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.SET_POS1, "", 0, pos.asLong(), 0L, null, null, 0, 0);
            if (ClientModeManager.hasBothSelections()) {
                long volume = ClientModeManager.getSelectionVolume();
                mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u533a\u57df\u5df2\u9009\u62e9\uff0c\u4f53\u79ef:")).append((Component)Component.literal((String)String.valueOf(volume))).append((Component)Component.literal((String)"\u00a77 (\u53f3\u952e\u7a7a\u6c14\u521b\u5efa\u5171\u4eab\u533a\u57df)")), true);
            }
        } else if (mode == ClientModeManager.InteractionMode.GLUE) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.GLUE_ADD_BLOCK, "", 0, pos.asLong(), 0L, null, null, 0, 0);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ClientModeManager.InteractionMode mode = ClientModeManager.getMode();
        if (mode == ClientModeManager.InteractionMode.NONE) {
            return;
        }
        if (mode == ClientModeManager.InteractionMode.REGION_EDIT) {
            return;
        }
        BlockPos pos = event.getPos();
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (mode == ClientModeManager.InteractionMode.SELECTION) {
            ClientModeManager.setSelectionPos2(pos);
            mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7b", "\u70b92:")).append((Component)Component.literal((String)ClientModeManager.formatPos(pos))), true);
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.SET_POS2, "", 0, 0L, pos.asLong(), null, null, 0, 0);
            if (ClientModeManager.hasBothSelections()) {
                long volume = ClientModeManager.getSelectionVolume();
                mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u533a\u57df\u5df2\u9009\u62e9\uff0c\u4f53\u79ef:")).append((Component)Component.literal((String)String.valueOf(volume))).append((Component)Component.literal((String)"\u00a77 (\u53f3\u952e\u7a7a\u6c14\u521b\u5efa\u5171\u4eab\u533a\u57df)")), true);
            }
        } else if (mode == ClientModeManager.InteractionMode.GLUE) {
            ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.GLUE_REMOVE_BLOCK, "", 0, pos.asLong(), 0L, null, null, 0, 0);
        }
    }

    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (ClientModeManager.getMode() != ClientModeManager.InteractionMode.SELECTION) {
            return;
        }
        if (!ClientModeManager.hasBothSelections()) {
            return;
        }
        ClientForgeEvents.sendToServer(WorkflowActionPacket.ActionType.CREATE_SHARED_REGION_FROM_SELECTION, "\u5171\u4eab\u533a\u57df", 0, 0L, 0L, null, null, 0, 0);
        ClientModeManager.clearSelection();
        mc.player.displayClientMessage((Component)Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u5171\u4eab\u533a\u57df\u5df2\u521b\u5efa!")), true);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            LayerRenderer.render(event);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        LayerHUD.render(event);
    }

    private static MutableComponent modeSwitchMessage() {
        UnaryOperator<Style> colorizer = style -> style.withColor(TextColor.fromRgb(ClientModeManager.getMode().getColor()));
        return Component.literal((String)UIConstants.formatMessage("\u00a7a", "\u6a21\u5f0f\u5207\u6362:")).append((Component)Component.literal((String)ClientModeManager.getMode().getDisplayName()).withStyle(colorizer));
    }

    private static void sendToServer(WorkflowActionPacket.ActionType action, String stringValue, int intValue, long pos1Long, long pos2Long, UUID uuid1, UUID uuid2, int posX, int posY) {
        NetworkHandler.INSTANCE.sendToServer((Object)new WorkflowActionPacket(action, stringValue, intValue, pos1Long, pos2Long, uuid1, uuid2, posX, posY));
    }
}

