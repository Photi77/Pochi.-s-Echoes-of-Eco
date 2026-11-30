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
        fillEmpty(ModItems.FILTERED_WATER_BUCKET.get(), ModBlocks.CLEAN_WATER_CAULDRON, 4);
        fillEmpty(ModItems.WHISKEY_BUCKET.get(), ModBlocks.WHISKEY_CAULDRON, 4);
        fillEmpty(ModItems.MAPLE_BUCKET.get(), ModBlocks.MAPLE_CAULDRON, 4);
        fillEmpty(ModItems.J_MALT_BUCKET.get(), ModBlocks.J_MALT_CAULDRON, 4);
        fillEmpty(ModItems.RICE_BUCKET.get(), ModBlocks.RICE_CAULDRON_PROCESSED, 4);
        fillEmpty(ModItems.SAKE_BUCKET.get(), ModBlocks.SAKE_CAULDRON, 4);
        fillEmpty(ModItems.WINE_BUCKET.get(), ModBlocks.WINE_CAULDRON, 4);
        fillEmpty(ModItems.WHITE_WINE_BUCKET.get(), ModBlocks.WHITE_WINE_CAULDRON, 4);
        fillEmpty(ModItems.MASH_BUCKET.get(), ModBlocks.MASH_CAULDRON_PROCESSED, 4);
        fillEmpty(ModItems.GRAPE.get(), ModBlocks.GRAPE_CAULDRON, 1);
        fillEmpty(Items.APPLE, ModBlocks.APPLE_CAULDRON, 1);
        fillEmpty(ModItems.LEMON.get(), ModBlocks.LEMON_CAULDRON, 1);
        fillEmpty(ModItems.PEACH.get(), ModBlocks.PEACH_CAULDRON, 1);
        fillEmpty(ModItems.PLUM.get(), ModBlocks.PLUM_CAULDRON, 1);
        fillEmpty(ModItems.BANANA.get(), ModBlocks.BANANA_CAULDRON, 1);
        fillEmpty(ModItems.ALMOND.get(), ModBlocks.ALMON_CAULDRON, 1);
        fillEmpty(ModItems.COCONUT.get(), ModBlocks.COCONUT_CAULDRON, 1);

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
        addBucket(CLEAN_WATER, ModItems.FILTERED_WATER_BUCKET.get(), true);

        //ウィスキー
        takeBucket(WHISKEY, ModItems.WHISKEY_BUCKET.get());
        takePortion(WHISKEY, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_WHISKEY.get());
        addBucket(WHISKEY, ModItems.WHISKEY_BUCKET.get(), true);

        //メープル
        takeBucket(MAPLE, ModItems.MAPLE_BUCKET.get());
        takePortion(MAPLE, Items.GLASS_BOTTLE, ModItems.MAPLE_SYRUP.get());
        addBucket(MAPLE, ModItems.MAPLE_BUCKET.get(), true);

        //酒作り過程
        //濾過水に米を入れます、濾過水12に対して米1で大釜を米蒸す前の1に変換
        convert(CLEAN_WATER, ModItems.RICE.get(), level -> level == 12, ModBlocks.RICE_CAULDRON_ROW, 1, false);
        //米1の大釜に米でプラスして12まで
        addPortion(R_RICE, ModItems.RICE.get(), false);
        //蒸した後の窯にバケツで蒸米バケツ
        takeBucket(P_RICE, ModItems.RICE_BUCKET.get());
        addBucket(P_RICE, ModItems.RICE_BUCKET.get(), false);
        addBucket(J_MALT, ModItems.J_MALT_BUCKET.get(), false);

        //おにぎり用
        takePortion(P_RICE, Items.BOWL, ModItems.RICE.get());
        //麹か蒸米の大釜にもう一つを追加すると麹と蒸米大釜に変化、その後、水を追加
        convert(J_MALT, ModItems.RICE_BUCKET.get(), level -> level == 4, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 8, true);
        convert(P_RICE, ModItems.J_MALT_BUCKET.get(), level -> level == 4, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 8, true);
        convert(P_MASH_RICE, ModItems.FILTERED_WATER_BUCKET.get(), level -> level == 8, ModBlocks.MASH_RICE_CAULDRON_PROCESSED, 12, true);
        takeBucket(P_YEAST, ModItems.YEAST_BUCKET.get());
        takeBucket(P_MASH, ModItems.MASH_BUCKET.get());
        addBucket(P_MASH, ModItems.MASH_BUCKET.get(), false);

        //酵母を入れて酒母
        convert(P_MASH_RICE, ModItems.JAPANESE_YEAST.get(), level -> level >= 8, ModBlocks.YEAST_STARTER_CAULDRON_ROW, 12, true);
        //酒母を入れてもろみ
        convert(P_MASH_RICE, ModItems.YEAST_BUCKET.get(), level -> level >= 8, ModBlocks.MASH_CAULDRON_ROW, 12, true);

        //酒
        takeBucket(SAKE, ModItems.SAKE_BUCKET.get());
        takePortion(SAKE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_SAKE.get());
        addBucket(SAKE, ModItems.SAKE_BUCKET.get(), true);

        //ワイン
        takeBucket(WINE, ModItems.WINE_BUCKET.get());
        takePortion(WINE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_RED_WINE.get());
        addBucket(WINE, ModItems.WINE_BUCKET.get(), true);

        //白ワイン
        takeBucket(WHITE_WINE, ModItems.WHITE_WINE_BUCKET.get());
        takePortion(WHITE_WINE, Items.GLASS_BOTTLE, ModItems.BOTTLE_OF_WHITE_WINE.get());
        addBucket(WHITE_WINE, ModItems.WHITE_WINE_BUCKET.get(), true);
        addPortion(GRAPE, ModItems.GRAPE.get(), true);
        takePortion(GRAPE_JUICE, Items.GLASS_BOTTLE, ModItems.GRAPE_JUICE.get());
        takePortion(WHITE_GRAPE_JUICE, ModItems.GRAPE_JUICE.get(), ModItems.GRAPE_JUICE.get());


        takePortion(WHITE_GRAPE_JUICE, Items.GLASS_BOTTLE, ModItems.GRAPE_JUICE.get());
        addPortion(APPLE, Items.APPLE, true);
        takePortion(APPLE_JUICE, Items.GLASS_BOTTLE, ModItems.APPLE_JUICE.get());
        addPortion(LEMON, ModItems.LEMON.get(), true);
        takePortion(LEMON_JUICE, Items.GLASS_BOTTLE, ModItems.LEMON_JUICE.get());
        addPortion(PEACH, ModItems.PEACH.get(), true);
        takePortion(PEACH_JUICE, Items.GLASS_BOTTLE, ModItems.PEACH_JUICE.get());
        addPortion(PLUM, ModItems.PLUM.get(), true);
        takePortion(PLUM_JUICE, Items.GLASS_BOTTLE, ModItems.PLUM_JUICE.get());
        addPortion(BANANA, ModItems.BANANA.get(), true);
        takePortion(BANANA_JUICE, Items.GLASS_BOTTLE, ModItems.BANANA_JUICE.get());
        addPortion(ALMOND, ModItems.ALMOND.get(), true);
        takePortion(ALMOND_JUICE, Items.GLASS_BOTTLE, ModItems.ALMOND_MILK.get());
        addPortion(COCONUT, ModItems.COCONUT.get(), true);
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

    /** 空の大釜に、材料や液体を入れる */
    private static void fillEmpty(Item item, Supplier<Block> cauldron, int amount) {
        EMPTY.map().put(item, (state, level, pos, player, hand, stack) -> {
            if (!level.isClientSide()) {
                player.awardStat(Stats.FILL_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                level.setBlockAndUpdate(pos, withLevel(cauldron, amount));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** 空のバケツで、4段分をくむ */
    private static void takeBucket(InteractionMap map, Item result) {
        take(map, Items.BUCKET, result, ModCauldronBlock::lowerFillLevel);
    }

    /** 瓶やボウルで、1段分をくむ */
    private static void takePortion(InteractionMap map, Item container, Item result) {
        take(map, container, result, ModCauldronBlock::lowerFillLevelBottle);
    }

    private static void take(InteractionMap map, Item container, Item result, LevelChange change) {
        map.map().put(container, (state, level, pos, player, hand, stack) -> {
            if (!level.isClientSide()) {
                Item item = stack.getItem();
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(result)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                change.apply(state, level, pos);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /**
     * バケツで、4段分を足す
     * @param returnBucket 空のバケツを返すか（false なら中身の入ったバケツのまま）
     */
    private static void addBucket(InteractionMap map, Item bucket, boolean returnBucket) {
        pour(map, bucket, amount -> amount != ModCauldronBlock.MAX_LEVEL, (state, level, pos, player, hand, stack) -> {
            if (returnBucket) {
                Item item = stack.getItem();
                emptyBucket(player, hand, stack);
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
            }
            ModCauldronBlock.addFillLevel(state, level, pos);
            return InteractionResult.SUCCESS;
        });
    }

    /**
     * 材料で、1段分を足す
     * @param consume 材料を減らすか
     */
    private static void addPortion(InteractionMap map, Item item, boolean consume) {
        pour(map, item, amount -> amount != ModCauldronBlock.MAX_LEVEL, (state, level, pos, player, hand, stack) -> {
            if (consume) {
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                stack.shrink(1);
            }
            ModCauldronBlock.addFillLevelBottle(state, level, pos);
            return InteractionResult.SUCCESS;
        });
    }

    /** 量が条件を満たすとき、材料を足して別の中身に変える */
    private static void convert(InteractionMap map, Item item, IntPredicate amount, Supplier<Block> result, int resultAmount, boolean returnBucket) {
        pour(map, item, amount, (state, level, pos, player, hand, stack) -> {
            if (returnBucket) {
                emptyBucket(player, hand, stack);
            }
            level.setBlock(pos, withLevel(result, resultAmount), 11);
            return InteractionResult.SUCCESS;
        });
    }

    private static void pour(InteractionMap map, Item item, IntPredicate amount, CauldronInteraction action) {
        map.map().put(item, (state, level, pos, player, hand, stack) -> {
            if (!amount.test(state.getValue(ModCauldronBlock.LEVEL_CAULDRON))) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                action.interact(state, level, pos, player, hand, stack);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static void emptyBucket(Player player, InteractionHand hand, ItemStack stack) {
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
    }

    private static BlockState withLevel(Supplier<Block> cauldron, int amount) {
        return cauldron.get().defaultBlockState().setValue(ModCauldronBlock.LEVEL_CAULDRON, amount);
    }

    /** 大釜の中身の量を変える処理 */
    @FunctionalInterface
    interface LevelChange {
        void apply(BlockState state, Level level, BlockPos pos);
    }
}
