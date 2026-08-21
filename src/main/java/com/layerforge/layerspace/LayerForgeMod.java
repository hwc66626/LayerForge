/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.world.ForgeChunkManager
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.layerforge.layerspace;

import com.layerforge.layerspace.config.LayerForgeConfig;
import com.layerforge.layerspace.network.NetworkHandler;
import com.layerforge.layerspace.registry.ModBlockEntities;
import com.layerforge.layerspace.registry.ModBlocks;
import com.layerforge.layerspace.registry.ModItems;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(value="layerforge")
public class LayerForgeMod {
    public static final String MOD_ID = "layerforge";
    public static final Logger LOGGER = LogManager.getLogger((String)"layerforge");

    public LayerForgeMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (IConfigSpec)LayerForgeConfig.SPEC);
        modBus.register(LayerForgeConfig.class);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ForgeChunkManager.setForcedChunkLoadingCallback((String)MOD_ID, (level, helper) -> helper.getBlockTickets().forEach((blockPos, chunkSets) -> {}));
        LOGGER.info("LayerForge \u8f85\u52a9\u578b\u6a21\u7ec4\u6784\u9020\u5b8c\u6210\uff08\u7ef4\u5ea6\u67b6\u6784\uff0c\u5feb\u6377\u952e\u9a71\u52a8\uff09");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            NetworkHandler.register();
            LOGGER.info("LayerForge \u591a\u5c42\u7a7a\u95f4\u6a21\u7ec4\u5df2\u52a0\u8f7d");
            LOGGER.info("\u5feb\u6377\u952e: K=\u83dc\u5355 G=\u9009\u62e9 B=\u80f6\u6c34 V=\u5b8c\u6210 [/]=\u5207\u5c42 N=\u6e05\u9664");
            LOGGER.info("\u67b6\u6784: \u6bcf\u5c42=\u72ec\u7acb\u7ef4\u5ea6, \u5171\u4eab\u533a\u5757=\u8de8\u7ef4\u5ea6\u540c\u6b65+\u5e38\u52a0\u8f7dticking");
        });
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> LOGGER.info("LayerForge \u5ba2\u6237\u7aef\u521d\u59cb\u5316\u5b8c\u6210"));
    }
}

