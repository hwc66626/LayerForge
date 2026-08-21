/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.layerforge.layerspace.registry;

import com.layerforge.layerspace.block.DimensionalConveyorBlockEntity;
import com.layerforge.layerspace.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final String MOD_ID = "layerforge";
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCK_ENTITY_TYPES, (String)"layerforge");
    public static final RegistryObject<BlockEntityType<DimensionalConveyorBlockEntity>> DIMENSIONAL_CONVEYOR_BE = BLOCK_ENTITIES.register("dimensional_conveyor", () -> BlockEntityType.Builder.of(DimensionalConveyorBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.DIMENSIONAL_CONVEYOR.get()}).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}

