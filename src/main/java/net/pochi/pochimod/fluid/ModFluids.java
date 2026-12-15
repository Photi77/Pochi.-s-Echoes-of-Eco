package net.pochi.pochimod.fluid;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.item.ModItems;

/**
 * 液体。26.4 から水源と流れが 1 つの液体になった（FluidType も無くなり、性質は Fluid.Properties に入る）。
 * 26.3 までの flowing_* は登録しない。見た目は client.ModClientExtensions。
 */
public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, PochiMod.MOD_ID);

    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_CLEAN =
            fluid("clean_fluid", 1, ModBlocks.CLEAN_WATER_BLOCK, ModItems.FILTERED_WATER_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_WHISKEY =
            fluid("whiskey_fluid", 1, ModBlocks.WHISKEY_BLOCK, ModItems.WHISKEY_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_MAPLE =
            fluid("maple_fluid", 1, ModBlocks.MAPLE_BLOCK, ModItems.MAPLE_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_SAKE =
            fluid("sake_fluid", 1, ModBlocks.SAKE_BLOCK, ModItems.SAKE_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_WINE =
            fluid("wine_fluid", 1, ModBlocks.WINE_BLOCK, ModItems.WINE_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_WHITE_WINE =
            fluid("white_wine_fluid", 1, ModBlocks.WHITE_WINE_BLOCK, ModItems.WHITE_WINE_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_MASH =
            fluid("mash_fluid", 5, ModBlocks.MASH_BLOCK, ModItems.MASH_BUCKET);
    public static final DeferredHolder<Fluid, PochiFluid> SOURCE_YEAST =
            fluid("yeast_fluid", 5, ModBlocks.YEAST_BLOCK, ModItems.YEAST_BUCKET);

    /** 26.3 までの slopeFindDistance(2) は全部同じ。levelDecreasePerBlock だけ液体ごとに違う */
    private static DeferredHolder<Fluid, PochiFluid> fluid(String name, int dropOff,
                                                           Supplier<? extends LiquidBlock> block,
                                                           DeferredHolder<Item, Item> bucket) {
        return FLUIDS.register(name, () -> new PochiFluid(
                Fluid.Properties.of()
                        .bucketItem(bucket.key())
                        .soundEvent(SoundEvents.BUCKET_FILL)
                        .drag(0.8F),
                block, 2, dropOff));
    }

    public static class PochiFluid extends BaseFlowingFluid {
        private final int slopeFindDistance;
        private final int dropOff;

        public PochiFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block, int slopeFindDistance, int dropOff) {
            super(properties, block);
            this.slopeFindDistance = slopeFindDistance;
            this.dropOff = dropOff;
        }

        @Override
        protected int getSlopeFindDistance(LevelReader level) {
            return slopeFindDistance;
        }

        @Override
        protected int getDropOff(LevelReader level) {
            return dropOff;
        }
    }

    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
    }
}
