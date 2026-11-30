package net.pochi.pochimod.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.custom.cauldrons.ModCauldronBlock;
import net.pochi.pochimod.item.ModItems;

import java.util.function.IntPredicate;
import java.util.function.Supplier;

public interface ModCauldronInteraction extends CauldronInteraction {

    CauldronInteraction.InteractionMap CLEAN_WATER = CauldronInteraction.newInteractionMap("pochimod_clean_water");
    CauldronInteraction.InteractionMap WHISKEY = CauldronInteraction.newInteractionMap("pochimod_whiskey");
    CauldronInteraction.InteractionMap ROW_WHISKEY = CauldronInteraction.newInteractionMap("pochimod_row_whiskey");
    CauldronInteraction.InteractionMap MAPLE = CauldronInteraction.newInteractionMap("pochimod_maple");
    CauldronInteraction.InteractionMap SAKE = CauldronInteraction.newInteractionMap("pochimod_sake");
    CauldronInteraction.InteractionMap WINE = CauldronInteraction.newInteractionMap("pochimod_wine");
    CauldronInteraction.InteractionMap WHITE_WINE = CauldronInteraction.newInteractionMap("pochimod_white_wine");

    CauldronInteraction.InteractionMap WHITE_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_white_liqueur");

    CauldronInteraction.InteractionMap HABU_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_habu_liqueur");
    CauldronInteraction.InteractionMap R_MASH = CauldronInteraction.newInteractionMap("pochimod_r_mash");
    CauldronInteraction.InteractionMap R_RICE = CauldronInteraction.newInteractionMap("pochimod_r_rice");
    CauldronInteraction.InteractionMap R_YEAST = CauldronInteraction.newInteractionMap("pochimod_r_yeast");
    CauldronInteraction.InteractionMap P_MASH = CauldronInteraction.newInteractionMap("pochimod_p_mash");
    CauldronInteraction.InteractionMap J_MALT = CauldronInteraction.newInteractionMap("pochimod_j_malt");
    CauldronInteraction.InteractionMap P_RICE = CauldronInteraction.newInteractionMap("pochimod_p_rice");
    CauldronInteraction.InteractionMap P_YEAST = CauldronInteraction.newInteractionMap("pochimod_p_yeast");
    CauldronInteraction.InteractionMap P_MASH_RICE = CauldronInteraction.newInteractionMap("pochimod_p_mash_rice");

    CauldronInteraction.InteractionMap GRAPE = CauldronInteraction.newInteractionMap("pochimod_grape");
    CauldronInteraction.InteractionMap GRAPE_JUICE = CauldronInteraction.newInteractionMap("pochimod_grape_juice");
    CauldronInteraction.InteractionMap WHITE_GRAPE_JUICE = CauldronInteraction.newInteractionMap("pochimod_white_grape_juice");
    CauldronInteraction.InteractionMap APPLE = CauldronInteraction.newInteractionMap("pochimod_apple");
    CauldronInteraction.InteractionMap APPLE_JUICE = CauldronInteraction.newInteractionMap("pochimod_apple_juice");
    CauldronInteraction.InteractionMap APPLE_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_apple_liqueur");
    CauldronInteraction.InteractionMap LEMON = CauldronInteraction.newInteractionMap("pochimod_lemon");
    CauldronInteraction.InteractionMap LEMON_JUICE = CauldronInteraction.newInteractionMap("pochimod_lemon_juice");
    CauldronInteraction.InteractionMap LEMON_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_lemon_liqueur");
    CauldronInteraction.InteractionMap PEACH = CauldronInteraction.newInteractionMap("pochimod_peach");
    CauldronInteraction.InteractionMap PEACH_JUICE = CauldronInteraction.newInteractionMap("pochimod_peach_juice");
    CauldronInteraction.InteractionMap PEACH_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_peach_liqueur");
    CauldronInteraction.InteractionMap PLUM = CauldronInteraction.newInteractionMap("pochimod_plum");
    CauldronInteraction.InteractionMap PLUM_JUICE = CauldronInteraction.newInteractionMap("pochimod_plum_juice");
    CauldronInteraction.InteractionMap PLUM_LIQUEUR = CauldronInteraction.newInteractionMap("pochimod_plum_liqueur");
    CauldronInteraction.InteractionMap BANANA = CauldronInteraction.newInteractionMap("pochimod_banana");
    CauldronInteraction.InteractionMap BANANA_JUICE = CauldronInteraction.newInteractionMap("pochimod_banana_juice");
    CauldronInteraction.InteractionMap ALMOND = CauldronInteraction.newInteractionMap("pochimod_almond");
    CauldronInteraction.InteractionMap ALMOND_JUICE = CauldronInteraction.newInteractionMap("pochimod_almond_juice");
    CauldronInteraction.InteractionMap COCONUT = CauldronInteraction.newInteractionMap("pochimod_coconut");
    CauldronInteraction.InteractionMap COCONUT_JUICE = CauldronInteraction.newInteractionMap("pochimod_coconut_juice");
    CauldronInteraction.InteractionMap COFFEE = CauldronInteraction.newInteractionMap("pochimod_coffee");

    CauldronInteraction.InteractionMap MUSK_COFFEE = CauldronInteraction.newInteractionMap("pochimod_musk_coffee");

    @Override
    InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack);

    static void bootstrap() {
        //空の大釜に入れる
        fillEmptyWithBucket(ModItems.FILTERED_WATER_BUCKET.get(), ModBlocks.CLEAN_WATER_CAULDRON);
        fillEmptyWithBucket(ModItems.WHISKEY_BUCKET.get(), ModBlocks.WHISKEY_CAULDRON);
        fillEmptyWithBucket(ModItems.MAPLE_BUCKET.get(), ModBlocks.MAPLE_CAULDRON);
        fillEmptyWithBucket(ModItems.J_MALT_BUCKET.get(), ModBlocks.J_MALT_CAULDRON);
        fillEmptyWithBucket(ModItems.RICE_BUCKET.get(), ModBlocks.RICE_CAULDRON_PROCESSED);
        fillEmptyWithBucket(ModItems.SAKE_BUCKET.get(), ModBlocks.SAKE_CAULDRON);
        fillEmptyWithBucket(ModItems.WINE_BUCKET.get(), ModBlocks.WINE_CAULDRON);
        fillEmptyWithBucket(ModItems.WHITE_WINE_BUCKET.get(), ModBlocks.WHITE_WINE_CAULDRON);
        fillEmptyWithBucket(ModItems.MASH_BUCKET.get(), ModBlocks.MASH_CAULDRON_PROCESSED);
        fillEmptyWithPortion(ModItems.GRAPE.get(), ModBlocks.GRAPE_CAULDRON);
        fillEmptyWithPortion(Items.APPLE, ModBlocks.APPLE_CAULDRON);
        fillEmptyWithPortion(ModItems.LEMON.get(), ModBlocks.LEMON_CAULDRON);
        fillEmptyWithPortion(ModItems.PEACH.get(), ModBlocks.PEACH_CAULDRON);
        fillEmptyWithPortion(ModItems.PLUM.get(), ModBlocks.PLUM_CAULDRON);
        fillEmptyWithPortion(ModItems.BANANA.get(), ModBlocks.BANANA_CAULDRON);
        fillEmptyWithPortion(ModItems.ALMOND.get(), ModBlocks.ALMON_CAULDRON);
        fillEmptyWithPortion(ModItems.COCONUT.get(), ModBlocks.COCONUT_CAULDRON);

        //水を濾過する
        WATER.map().put(ModItems.BAKED_ALUM.get(), (p_175704_, p_175705_, p_175706_, p_175707_, p_175708_, p_175709_) -> {
            if (p_175704_.getValue(LayeredCauldronBlock.LEVEL) == 3) {
                if (!p_175705_.isClientSide()) {
                    p_175709_.shrink(1);
                    p_175705_.setBlock(p_175706_,ModBlocks.CLEAN_WATER_CAULDRON.get().defaultBlockState().setValue(ModCauldronBlock.LEVEL_CAULDRON, Integer.valueOf(12)),11);
                    p_175705_.playSound((Player)null, p_175706_, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    p_175705_.gameEvent((Entity)null, GameEvent.FLUID_PLACE, p_175706_);
                }
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
        });

        //濾過水
        takeBucket(CLEAN_WATER, ModItems.FILTERED_WATER_BUCKET.get());
        takePortion(CLEAN_WATER, Items.GLASS_BOTTLE, ModItems.FILTERED_WATER.get());
        addBucket(CLEAN_WATER, ModItems.FILTERED_WATER_BUCKET.get());

        //ウィスキー
        takeBucket(WHISKEY, ModItems.WHISKEY_BUCKET.get());
        takePortion(WHISKEY, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_WHISKEY.get());
        addBucket(WHISKEY, ModItems.WHISKEY_BUCKET.get());

        //メープル
        takeBucket(MAPLE, ModItems.MAPLE_BUCKET.get());
        takePortion(MAPLE, Items.GLASS_BOTTLE, ModItems.MAPLE_SYRUP.get());
        addBucket(MAPLE, ModItems.MAPLE_BUCKET.get());

        //酒作り過程
        //濾過水に米を入れます、濾過水12に対して米1で大釜を米蒸す前の1に変換
        convert(CLEAN_WATER, ModItems.RICE.get(), level -> level == 12, ModBlocks.RICE_CAULDRON_ROW, 1);
        //米1の大釜に米でプラスして12まで
        addPortion(R_RICE, ModItems.RICE.get());
        //蒸した後の窯にバケツで蒸米バケツ
        takeBucket(P_RICE, ModItems.RICE_BUCKET.get());
        addBucket(P_RICE, ModItems.RICE_BUCKET.get());
        addBucket(J_MALT, ModItems.J_MALT_BUCKET.get());

        //おにぎり用
        takePortion(P_RICE, Items.BOWL, ModItems.RICE.get());
        //麹か蒸米の大釜にもう一つを追加すると麹と蒸米大釜に変化、その後、水を追加
        convertWithBucket(J_MALT, ModItems.RICE_BUCKET.get(), level -> level == 4, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 8);
        convertWithBucket(P_RICE, ModItems.J_MALT_BUCKET.get(), level -> level == 4, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 8);
        convertWithBucket(P_MASH_RICE, ModItems.FILTERED_WATER_BUCKET.get(), level -> level == 8, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 12);
        takeBucket(P_YEAST, ModItems.YEAST_BUCKET.get());
        takeBucket(P_MASH, ModItems.MASH_BUCKET.get());
        addBucket(P_MASH, ModItems.MASH_BUCKET.get());

        //酵母を入れて酒母
        convert(P_MASH_RICE, ModItems.JAPANESE_YEAST.get(), level -> level >= 8, ModBlocks.YEAST_STARTER_CAULDRON_ROW, 12);
        //酒母を入れてもろみ
        convertWithBucket(P_MASH_RICE, ModItems.YEAST_BUCKET.get(), level -> level >= 8, ModBlocks.MASH_CAULDRON_ROW, 12);

        //酒
        takeBucket(SAKE, ModItems.SAKE_BUCKET.get());
        takePortion(SAKE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_SAKE.get());
        addBucket(SAKE, ModItems.SAKE_BUCKET.get());

        //ワイン
        takeBucket(WINE, ModItems.WINE_BUCKET.get());
        takePortion(WINE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_RED_WINE.get());
        addBucket(WINE, ModItems.WINE_BUCKET.get());

        //白ワイン
        takeBucket(WHITE_WINE, ModItems.WHITE_WINE_BUCKET.get());
        takePortion(WHITE_WINE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_WHITE_WINE.get());
        addBucket(WHITE_WINE, ModItems.WHITE_WINE_BUCKET.get());
        addPortion(GRAPE, ModItems.GRAPE.get());
        takePortion(GRAPE_JUICE, Items.GLASS_BOTTLE, ModItems.GRAPE_JUICE.get());
        takePortion(WHITE_GRAPE_JUICE, ModItems.GRAPE_JUICE.get(), ModItems.GRAPE_JUICE.get());
        takePortion(WHITE_GRAPE_JUICE, Items.GLASS_BOTTLE, ModItems.GRAPE_JUICE.get());
        addPortion(APPLE, Items.APPLE);
        takePortion(APPLE_JUICE, Items.GLASS_BOTTLE, ModItems.APPLE_JUICE.get());
        addPortion(LEMON, ModItems.LEMON.get());
        takePortion(LEMON_JUICE, Items.GLASS_BOTTLE, ModItems.LEMON_JUICE.get());
        addPortion(PEACH, ModItems.PEACH.get());
        takePortion(PEACH_JUICE, Items.GLASS_BOTTLE, ModItems.PEACH_JUICE.get());
        addPortion(PLUM, ModItems.PLUM.get());
        takePortion(PLUM_JUICE, Items.GLASS_BOTTLE, ModItems.PLUM_JUICE.get());
        addPortion(BANANA, ModItems.BANANA.get());
        takePortion(BANANA_JUICE, Items.GLASS_BOTTLE, ModItems.BANANA_JUICE.get());
        addPortion(ALMOND, ModItems.ALMOND.get());
        takePortion(ALMOND_JUICE, Items.GLASS_BOTTLE, ModItems.ALMOND_MILK.get());
        addPortion(COCONUT, ModItems.COCONUT.get());
        takePortion(COCONUT_JUICE, Items.GLASS_BOTTLE, ModItems.COCONUT_MILK.get());
        takePortion(WHITE_LIQUEUR, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_WHITE_LIQUOR.get());
        takePortion(HABU_LIQUEUR, Items.GLASS_BOTTLE, ModItems.HABU_LIQUEUR.get());
        takePortion(COFFEE, Items.GLASS_BOTTLE, ModItems.COFFEE.get());
        takePortion(MUSK_COFFEE, Items.GLASS_BOTTLE, ModItems.MUSK_COFFEE.get());
        takePortion(APPLE_LIQUEUR, Items.GLASS_BOTTLE, ModItems.APPLE_LIQUEUR.get());
        takePortion(PEACH_LIQUEUR, Items.GLASS_BOTTLE, ModItems.PEACH_LIQUEUR.get());
        takePortion(PLUM_LIQUEUR, Items.GLASS_BOTTLE, ModItems.PLUM_LIQUEUR.get());
        takePortion(LEMON_LIQUEUR, Items.GLASS_BOTTLE, ModItems.LEMON_LIQUEUR.get());
    }

    /** 空の大釜に、バケツで4段分を入れる */
    private static void fillEmptyWithBucket(Item bucket, Supplier<Block> cauldron) {
        fillEmpty(bucket, cauldron, ModCauldronBlock.BUCKET_LEVELS, ModCauldronInteraction::emptyBucket);
    }

    /** 空の大釜に、材料を1段分入れる */
    private static void fillEmptyWithPortion(Item item, Supplier<Block> cauldron) {
        fillEmpty(item, cauldron, 1, ModCauldronInteraction::consumeOne);
    }

    private static void fillEmpty(Item item, Supplier<Block> cauldron, int amount, ItemUse use) {
        EMPTY.map().put(item, (state, level, pos, player, hand, stack) -> {
            if (!level.isClientSide()) {
                player.awardStat(Stats.FILL_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                use.apply(player, hand, stack);
                level.setBlockAndUpdate(pos, withLevel(cauldron, amount));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** 空のバケツで、4段分をくむ */
    private static void takeBucket(InteractionMap map, Item result) {
        take(map, Items.BUCKET, result, ModCauldronBlock.BUCKET_LEVELS);
    }

    /** 瓶やボウルで、1段分をくむ */
    private static void takePortion(InteractionMap map, Item container, Item result) {
        take(map, container, result, 1);
    }

    private static void take(InteractionMap map, Item container, Item result, int amount) {
        map.map().put(container, (state, level, pos, player, hand, stack) -> {
            if (state.getValue(ModCauldronBlock.LEVEL_CAULDRON) < amount) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(result)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(container));
                ModCauldronBlock.changeLevel(state, level, pos, -amount);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** バケツで、4段分を足す */
    private static void addBucket(InteractionMap map, Item bucket) {
        add(map, bucket, ModCauldronBlock.BUCKET_LEVELS, ModCauldronInteraction::emptyBucket);
    }

    /** 材料で、1段分を足す */
    private static void addPortion(InteractionMap map, Item item) {
        add(map, item, 1, ModCauldronInteraction::consumeOne);
    }

    private static void add(InteractionMap map, Item item, int amount, ItemUse use) {
        pour(map, item, level -> level + amount <= ModCauldronBlock.MAX_LEVEL, use,
                (state, level, pos) -> ModCauldronBlock.changeLevel(state, level, pos, amount));
    }

    /** 量が条件を満たすとき、材料を足して別の中身に変える */
    private static void convert(InteractionMap map, Item item, IntPredicate amount, Supplier<Block> result, int resultAmount) {
        pour(map, item, amount, ModCauldronInteraction::consumeOne,
                (state, level, pos) -> level.setBlock(pos, withLevel(result, resultAmount), 11));
    }

    /** 量が条件を満たすとき、バケツの中身を足して別の中身に変える */
    private static void convertWithBucket(InteractionMap map, Item bucket, IntPredicate amount, Supplier<Block> result, int resultAmount) {
        pour(map, bucket, amount, ModCauldronInteraction::emptyBucket,
                (state, level, pos) -> level.setBlock(pos, withLevel(result, resultAmount), 11));
    }

    private static void pour(InteractionMap map, Item item, IntPredicate amount, ItemUse use, ContentChange change) {
        map.map().put(item, (state, level, pos, player, hand, stack) -> {
            if (!amount.test(state.getValue(ModCauldronBlock.LEVEL_CAULDRON))) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                use.apply(player, hand, stack);
                change.apply(state, level, pos);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** 材料を1つ減らす（クリエイティブでは減らない） */
    private static void consumeOne(Player player, InteractionHand hand, ItemStack stack) {
        stack.consume(1, player);
    }

    /** 中身を使い、空のバケツに替える */
    private static void emptyBucket(Player player, InteractionHand hand, ItemStack stack) {
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
    }

    private static BlockState withLevel(Supplier<Block> cauldron, int amount) {
        return cauldron.get().defaultBlockState().setValue(ModCauldronBlock.LEVEL_CAULDRON, amount);
    }

    /** 手に持ったものの使い方 */
    @FunctionalInterface
    interface ItemUse {
        void apply(Player player, InteractionHand hand, ItemStack stack);
    }

    /** 大釜の中身を変える処理 */
    @FunctionalInterface
    interface ContentChange {
        void apply(BlockState state, Level level, BlockPos pos);
    }
}
