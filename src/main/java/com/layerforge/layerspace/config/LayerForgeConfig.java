/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.event.config.ModConfigEvent$Loading
 *  net.minecraftforge.fml.event.config.ModConfigEvent$Reloading
 */
package com.layerforge.layerspace.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;

public class LayerForgeConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MAX_LAYERS_PER_SPACE;
    public static final ForgeConfigSpec.IntValue MAX_SPACES_PER_WORLD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LAYER_RENDERING;
    public static final ForgeConfigSpec.DoubleValue LAYER_OUTLINE_OPACITY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GLUE_MECHANIC;
    public static final ForgeConfigSpec.IntValue MAX_GLUE_GROUP_SIZE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LAYER_FLIGHT;
    public static final ForgeConfigSpec.DoubleValue FLIGHT_SPEED_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue FLIGHT_CANCEL_FALL_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue RESPECT_EXTERNAL_FLIGHT;

    public static void register(IEventBus bus) {
        bus.register(LayerForgeConfig.class);
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
    }

    static {
        BUILDER.push("general");
        MAX_LAYERS_PER_SPACE = BUILDER.comment(new String[]{"\u6bcf\u4e2a\u7a7a\u95f4\u6700\u591a\u53ef\u521b\u5efa\u7684\u5c42\u6570", "Maximum layers per space"}).defineInRange("maxLayersPerSpace", 16, 2, 64);
        MAX_SPACES_PER_WORLD = BUILDER.comment(new String[]{"\u6bcf\u4e2a\u4e16\u754c\u6700\u591a\u53ef\u521b\u5efa\u7684\u7a7a\u95f4\u6570", "Maximum spaces per world"}).defineInRange("maxSpacesPerWorld", 32, 1, 256);
        BUILDER.pop();
        BUILDER.push("rendering");
        ENABLE_LAYER_RENDERING = BUILDER.comment(new String[]{"\u662f\u5426\u542f\u7528\u5c42\u8fb9\u754c\u6e32\u67d3", "Enable layer boundary rendering"}).define("enableLayerRendering", true);
        LAYER_OUTLINE_OPACITY = BUILDER.comment(new String[]{"\u5c42\u8fb9\u754c\u7ebf\u900f\u660e\u5ea6 (0.0-1.0)", "Layer outline opacity"}).defineInRange("layerOutlineOpacity", 0.5, 0.0, 1.0);
        BUILDER.pop();
        BUILDER.push("glue");
        ENABLE_GLUE_MECHANIC = BUILDER.comment(new String[]{"\u662f\u5426\u542f\u7528\u80f6\u6c34\u673a\u5236", "Enable glue mechanic"}).define("enableGlueMechanic", true);
        MAX_GLUE_GROUP_SIZE = BUILDER.comment(new String[]{"\u6bcf\u4e2a\u80f6\u6c34\u7ec4\u6700\u5927\u65b9\u5757\u6570", "Maximum blocks per glue group"}).defineInRange("maxGlueGroupSize", 256, 1, 4096);
        BUILDER.pop();
        BUILDER.push("flight");
        ENABLE_LAYER_FLIGHT = BUILDER.comment(new String[]{"\u5728\u975e\u57fa\u7840\u5c42\u662f\u5426\u81ea\u52a8\u542f\u7528\u98de\u884c", "Enable auto flight in non-base layers"}).define("enableLayerFlight", true);
        FLIGHT_SPEED_MULTIPLIER = BUILDER.comment(new String[]{"\u98de\u884c\u901f\u5ea6\u500d\u7387 (1.0=\u6b63\u5e38)", "Flight speed multiplier"}).defineInRange("flightSpeedMultiplier", 1.0, 0.1, 10.0);
        FLIGHT_CANCEL_FALL_DAMAGE = BUILDER.comment(new String[]{"\u975e\u57fa\u7840\u5c42\u662f\u5426\u53d6\u6d88\u5760\u843d\u4f24\u5bb3", "Cancel fall damage in non-base layers"}).define("flightCancelFallDamage", true);
        RESPECT_EXTERNAL_FLIGHT = BUILDER.comment(new String[]{"\u662f\u5426\u5c0a\u91cd\u5176\u4ed6\u6a21\u7ec4\u63d0\u4f9b\u7684\u98de\u884c\u80fd\u529b", "Respect external flight sources from other mods"}).define("respectExternalFlight", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}

