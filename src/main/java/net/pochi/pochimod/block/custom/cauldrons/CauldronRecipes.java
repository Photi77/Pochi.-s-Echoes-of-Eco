package net.pochi.pochimod.block.custom.cauldrons;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.item.ModItems;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** 大釜の中身が、別の中身に変わる条件の一覧。飲み物を足すときはここに足す */
final class CauldronRecipes {

    private CauldronRecipes() {}

    private record Change(Supplier<? extends Block> from, Supplier<? extends Block> to) {}

    private record ItemChange(Supplier<? extends Block> from, Supplier<? extends ItemLike> item, Supplier<? extends Block> to) {}

    /** 踏んで搾る */
    private static final List<Change> PRESS = List.of(
            new Change(ModBlocks.GRAPE_CAULDRON, ModBlocks.GRAPE_JUICE_CAULDRON),
            new Change(ModBlocks.APPLE_CAULDRON, ModBlocks.APPLE_JUICE_CAULDRON),
            new Change(ModBlocks.LEMON_CAULDRON, ModBlocks.LEMON_JUICE_CAULDRON),
            new Change(ModBlocks.PEACH_CAULDRON, ModBlocks.PEACH_JUICE_CAULDRON),
            new Change(ModBlocks.PLUM_CAULDRON, ModBlocks.PLUM_JUICE_CAULDRON),
            new Change(ModBlocks.BANANA_CAULDRON, ModBlocks.BANANA_JUICE_CAULDRON),
            new Change(ModBlocks.ALMON_CAULDRON, ModBlocks.ALMON_JUICE_CAULDRON),
            new Change(ModBlocks.COCONUT_CAULDRON, ModBlocks.COCONUT_JUICE_CAULDRON)
    );

    /** 材料を投げ入れる（材料を1つ使う） */
    private static final List<ItemChange> THROW_IN = List.of(
            new ItemChange(ModBlocks.CLEAN_WATER_CAULDRON, ModItems.RICE, ModBlocks.MASH_RICE_CAULDRON_PROCESSED),
            new ItemChange(ModBlocks.CLEAN_WATER_CAULDRON, () -> Items.WHEAT, ModBlocks.ROW_WHISKEY_CAULDRON),
            new ItemChange(ModBlocks.MASH_RICE_CAULDRON_PROCESSED, ModItems.JAPANESE_YEAST, ModBlocks.MASH_CAULDRON_PROCESSED),
            new ItemChange(ModBlocks.WHITE_LIQUEUR_CAULDRON, ModItems.LEMON, ModBlocks.LEMON_LIQUEUR_CAULDRON),
            new ItemChange(ModBlocks.WHITE_LIQUEUR_CAULDRON, ModItems.PEACH, ModBlocks.PEACH_LIQUEUR_CAULDRON),
            new ItemChange(ModBlocks.WHITE_LIQUEUR_CAULDRON, ModItems.PLUM, ModBlocks.PLUM_LIQUEUR_CAULDRON),
            new ItemChange(ModBlocks.WHITE_LIQUEUR_CAULDRON, () -> Items.APPLE, ModBlocks.APPLE_LIQUEUR_CAULDRON)
    );

    /** 材料を持って右クリックする（材料を1つ使う） */
    private static final List<ItemChange> USE = List.of(
            new ItemChange(ModBlocks.CLEAN_WATER_CAULDRON, () -> Items.WHEAT, ModBlocks.MASH_CAULDRON_PROCESSED),
            new ItemChange(ModBlocks.CLEAN_WATER_CAULDRON, ModItems.COFFEE_BEANS, ModBlocks.COFFEE_CAULDRON),
            new ItemChange(ModBlocks.CLEAN_WATER_CAULDRON, ModItems.MUSK_COFFEE_BEANS, ModBlocks.MUSK_COFFEE_CAULDRON),
            new ItemChange(ModBlocks.WHITE_LIQUEUR_CAULDRON, ModItems.HABU, ModBlocks.HABU_LIQUEUR_CAULDRON),
            // ミョウバンで皮と色を除くと、白ブドウの搾り汁になる
            new ItemChange(ModBlocks.GRAPE_JUICE_CAULDRON, ModItems.BAKED_ALUM, ModBlocks.WHITE_GRAPE_JUICE_CAULDRON)
    );

    /** 焚き火で加熱する */
    private static final List<Change> HEAT = List.of(
            new Change(ModBlocks.RICE_CAULDRON_ROW, ModBlocks.RICE_CAULDRON_PROCESSED),
            new Change(ModBlocks.ROW_WHISKEY_CAULDRON, ModBlocks.WHISKEY_CAULDRON),
            new Change(ModBlocks.MASH_CAULDRON_PROCESSED, ModBlocks.WHITE_LIQUEUR_CAULDRON)
    );

    /** 発酵させる */
    private static final List<Change> FERMENT = List.of(
            new Change(ModBlocks.YEAST_STARTER_CAULDRON_ROW, ModBlocks.YEAST_STARTER_CAULDRON_PROCESSED),
            new Change(ModBlocks.MASH_CAULDRON_ROW, ModBlocks.MASH_CAULDRON_PROCESSED),
            new Change(ModBlocks.MASH_CAULDRON_PROCESSED, ModBlocks.SAKE_CAULDRON),
            new Change(ModBlocks.GRAPE_JUICE_CAULDRON, ModBlocks.WINE_CAULDRON),
            new Change(ModBlocks.WHITE_GRAPE_JUICE_CAULDRON, ModBlocks.WHITE_WINE_CAULDRON)
    );

    static Optional<Block> pressed(BlockState state) {
        return find(PRESS, state);
    }

    static Optional<Block> heated(BlockState state) {
        return find(HEAT, state);
    }

    static Optional<Block> fermented(BlockState state) {
        return find(FERMENT, state);
    }

    static Optional<Block> thrownIn(BlockState state, ItemStack stack) {
        return find(THROW_IN, state, stack);
    }

    static Optional<Block> usedOn(BlockState state, ItemStack stack) {
        return find(USE, state, stack);
    }

    private static Optional<Block> find(List<Change> changes, BlockState state) {
        for (Change change : changes) {
            if (state.is(change.from().get())) return Optional.of(change.to().get());
        }
        return Optional.empty();
    }

    private static Optional<Block> find(List<ItemChange> changes, BlockState state, ItemStack stack) {
        for (ItemChange change : changes) {
            if (state.is(change.from().get()) && stack.is(change.item().get().asItem())) return Optional.of(change.to().get());
        }
        return Optional.empty();
    }
}
