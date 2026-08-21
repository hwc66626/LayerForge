/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.layerforge.layerspace.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(value=Dist.CLIENT)
@Mod.EventBusSubscriber(modid="layerforge", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public class ClientEvents {
    private static final String KEY_CATEGORY = "key.categories.layerforge";
    public static final KeyMapping OPEN_MENU = new KeyMapping("key.layerforge.open_menu", InputConstants.Type.KEYSYM, 75, "key.categories.layerforge");
    public static final KeyMapping TOGGLE_SELECTION = new KeyMapping("key.layerforge.toggle_selection", InputConstants.Type.KEYSYM, 71, "key.categories.layerforge");
    public static final KeyMapping TOGGLE_GLUE = new KeyMapping("key.layerforge.toggle_glue", InputConstants.Type.KEYSYM, 66, "key.categories.layerforge");
    public static final KeyMapping FINISH_GLUE = new KeyMapping("key.layerforge.finish_glue", InputConstants.Type.KEYSYM, 86, "key.categories.layerforge");
    public static final KeyMapping NEXT_LAYER = new KeyMapping("key.layerforge.next_layer", InputConstants.Type.KEYSYM, 93, "key.categories.layerforge");
    public static final KeyMapping PREV_LAYER = new KeyMapping("key.layerforge.prev_layer", InputConstants.Type.KEYSYM, 91, "key.categories.layerforge");
    public static final KeyMapping CLEAR_SELECTION = new KeyMapping("key.layerforge.clear_selection", InputConstants.Type.KEYSYM, 78, "key.categories.layerforge");
    public static final KeyMapping TOGGLE_FLIGHT = new KeyMapping("key.layerforge.toggle_flight", InputConstants.Type.KEYSYM, 80, "key.categories.layerforge");
    public static final KeyMapping TOGGLE_LOCK = new KeyMapping("key.layerforge.toggle_lock", InputConstants.Type.KEYSYM, 74, "key.categories.layerforge");
    public static final KeyMapping TOGGLE_REGION_EDIT = new KeyMapping("key.layerforge.toggle_region_edit", InputConstants.Type.KEYSYM, 72, "key.categories.layerforge");

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
        event.register(TOGGLE_SELECTION);
        event.register(TOGGLE_GLUE);
        event.register(FINISH_GLUE);
        event.register(NEXT_LAYER);
        event.register(PREV_LAYER);
        event.register(CLEAR_SELECTION);
        event.register(TOGGLE_FLIGHT);
        event.register(TOGGLE_LOCK);
        event.register(TOGGLE_REGION_EDIT);
    }
}

