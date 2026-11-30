package net.pochi.pochimod.block.custom.cauldrons;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 中身が12段階の大釜。中身が別の大釜に変わる条件は {@link CauldronRecipes} にまとめる。
 * バケツや瓶での出し入れは {@link net.pochi.pochimod.util.ModCauldronInteraction}。
 */
public class ModCauldronBlock extends AbstractCauldronBlock {
    public static final int MAX_LEVEL = 12;
    public static final IntegerProperty LEVEL_CAULDRON = IntegerProperty.create("level", 1, MAX_LEVEL);

    public ModCauldronBlock(Properties properties, CauldronInteraction.InteractionMap interactions) {
        super(properties, interactions);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL_CAULDRON, MAX_LEVEL));
    }

    @Override
    protected MapCodec<? extends ModCauldronBlock> codec() {
        return simpleCodec(properties -> new ModCauldronBlock(properties, this.interactions));
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL_CAULDRON) == MAX_LEVEL;
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return (6.0D + state.getValue(LEVEL_CAULDRON) * 3.0D) / 16.0D;
    }

    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
        if (!isFull(state)) {
            BlockState filled = state.cycle(LEVEL_CAULDRON);
            level.setBlockAndUpdate(pos, filled);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(filled));
        }
    }

    /** 踏んで搾る、材料を投げ入れる */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean inside) {
        if (level.isClientSide() || !isInsideContent(state, pos, entity)) return;

        CauldronRecipes.pressed(state).ifPresent(result -> convert(state, level, pos, result));

        if (entity instanceof ItemEntity item) {
            CauldronRecipes.thrownIn(state, item.getItem()).ifPresent(result -> {
                convert(state, level, pos, result);
                item.discard();
            });
        }
    }

    private boolean isInsideContent(BlockState state, BlockPos pos, Entity entity) {
        return entity.getY() < pos.getY() + getContentHeight(state)
                && entity.getX() > pos.getX() && entity.getX() < pos.getX() + 1.0D
                && entity.getZ() > pos.getZ() && entity.getZ() < pos.getZ() + 1.0D;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        CauldronRecipes.usedOn(state, stack).ifPresent(result -> convert(state, level, pos, result));
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    /** 下に焚き火があれば加熱、なければ発酵が進む。量がいっぱいのときだけ変わる */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isFull(state)) return;

        boolean heated = level.getBlockState(pos.below()).is(Blocks.CAMPFIRE);
        (heated ? CauldronRecipes.heated(state) : CauldronRecipes.fermented(state))
                .ifPresent(result -> convert(state, level, pos, result));
    }

    /** 量を変えずに、中身だけを変える */
    private static void convert(BlockState state, Level level, BlockPos pos, Block result) {
        level.setBlockAndUpdate(pos, result.defaultBlockState().setValue(LEVEL_CAULDRON, state.getValue(LEVEL_CAULDRON)));
    }

    public static void lowerFillLevel(BlockState p_153560_, Level p_153561_, BlockPos p_153562_) {
        int i = p_153560_.getValue(LEVEL_CAULDRON) - 4;
        BlockState blockstate = i == 0 ? Blocks.CAULDRON.defaultBlockState() : p_153560_.setValue(LEVEL_CAULDRON, Integer.valueOf(i));
        p_153561_.setBlockAndUpdate(p_153562_, blockstate);
        p_153561_.gameEvent(GameEvent.BLOCK_CHANGE, p_153562_, GameEvent.Context.of(blockstate));
    }

    public static void addFillLevel(BlockState p_153560_, Level p_153561_, BlockPos p_153562_) {
        int i = p_153560_.getValue(LEVEL_CAULDRON) + 4;
        BlockState blockstate = i == 0 ? Blocks.CAULDRON.defaultBlockState() : p_153560_.setValue(LEVEL_CAULDRON, Integer.valueOf(i));
        p_153561_.setBlockAndUpdate(p_153562_, blockstate);
        p_153561_.gameEvent(GameEvent.BLOCK_CHANGE, p_153562_, GameEvent.Context.of(blockstate));
    }

    public static void lowerFillLevelBottle(BlockState p_153560_, Level p_153561_, BlockPos p_153562_) {
        int i = p_153560_.getValue(LEVEL_CAULDRON) - 1;
        BlockState blockstate = i == 0 ? Blocks.CAULDRON.defaultBlockState() : p_153560_.setValue(LEVEL_CAULDRON, Integer.valueOf(i));
        p_153561_.setBlockAndUpdate(p_153562_, blockstate);
        p_153561_.gameEvent(GameEvent.BLOCK_CHANGE, p_153562_, GameEvent.Context.of(blockstate));
    }

    public static void addFillLevelBottle(BlockState p_153560_, Level p_153561_, BlockPos p_153562_) {
        int i = p_153560_.getValue(LEVEL_CAULDRON) + 1;
        BlockState blockstate = i == 0 ? Blocks.CAULDRON.defaultBlockState() : p_153560_.setValue(LEVEL_CAULDRON, Integer.valueOf(i));
        p_153561_.setBlockAndUpdate(p_153562_, blockstate);
        p_153561_.gameEvent(GameEvent.BLOCK_CHANGE, p_153562_, GameEvent.Context.of(blockstate));
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(LEVEL_CAULDRON);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL_CAULDRON);
    }
}
