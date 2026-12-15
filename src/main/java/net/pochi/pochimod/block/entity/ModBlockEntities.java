package net.pochi.pochimod.block.entity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.entity.custom.*;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PochiMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BubbleEntity>> BUBBLE_ENTITY =
            BLOCK_ENTITIES.register("bubble", () ->
                    new BlockEntityType<>(BubbleEntity::new, ModBlocks.BUBBLE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotteryOnWheelBlockEntity>> POTTERY_ON_WHEEL =
            BLOCK_ENTITIES.register("pottery_on_wheel", () ->
                    new BlockEntityType<>(PotteryOnWheelBlockEntity::new, ModBlocks.POTTERY_ON_WHEEL.get()));


    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

}
