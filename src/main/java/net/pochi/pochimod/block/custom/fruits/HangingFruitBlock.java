package net.pochi.pochimod.block.custom.fruits;
import net.minecraft.world.level.block.BonemealSource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * 葉の下にぶら下がる実（マングローブの胎生種子と同じ仕組み）。
 * HANGING=false のときは苗木として振る舞う。
 */
public class HangingFruitBlock extends SaplingBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
    public static final int MAX_AGE = 4;
    private static final VoxelShape[] SHAPE_PER_AGE = new VoxelShape[]{Block.box(7.0D, 13.0D, 7.0D, 9.0D, 16.0D, 9.0D), Block.box(7.0D, 10.0D, 7.0D, 9.0D, 16.0D, 9.0D), Block.box(7.0D, 7.0D, 7.0D, 9.0D, 16.0D, 9.0D), Block.box(7.0D, 3.0D, 7.0D, 9.0D, 16.0D, 9.0D), Block.box(7.0D, 0.0D, 7.0D, 9.0D, 16.0D, 9.0D)};

    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;

    private final Supplier<? extends ItemLike> fruit;
    private final Supplier<? extends Block> leaves;

    /**
     * @param grower 地面に植えたときに育つ木
     * @param fruit  収穫できるアイテム
     * @param leaves ぶら下がれる葉
     */
    public HangingFruitBlock(Properties p_221449_, TreeGrower grower, Supplier<? extends ItemLike> fruit, Supplier<? extends Block> leaves) {
        super(grower, p_221449_);
        this.fruit = fruit;
        this.leaves = leaves;
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, Integer.valueOf(0)).setValue(AGE, Integer.valueOf(0)).setValue(WATERLOGGED, Boolean.valueOf(false)).setValue(HANGING, Boolean.valueOf(false)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> p_221484_) {
        p_221484_.add(STAGE).add(AGE).add(WATERLOGGED).add(HANGING);
    }

    protected boolean mayPlaceOn(BlockState p_221496_, BlockGetter p_221497_, BlockPos p_221498_) {
        return super.mayPlaceOn(p_221496_, p_221497_, p_221498_) || p_221496_.is(Blocks.CLAY);
    }

    public VoxelShape getShape(BlockState p_221468_, BlockGetter p_221469_, BlockPos p_221470_, CollisionContext p_221471_) {
        Vec3 vec3 = p_221468_.getOffset(p_221470_);
        VoxelShape voxelshape;
        if (!p_221468_.getValue(HANGING)) {
            voxelshape = SHAPE_PER_AGE[4];
        } else {
            voxelshape = SHAPE_PER_AGE[p_221468_.getValue(AGE)];
        }

        return voxelshape.move(vec3.x, vec3.y, vec3.z);
    }

    public boolean canSurvive(BlockState p_221473_, LevelReader p_221474_, BlockPos p_221475_) {
        return isHanging(p_221473_) ? p_221474_.getBlockState(p_221475_.above()).is(this.leaves.get()) : super.canSurvive(p_221473_, p_221474_, p_221475_);
    }

    /**
     * Update the provided state given the provided neighbor direction and neighbor state, returning a new state.
     * For example, fences make their connections to the passed in state if possible, and wet concrete powder immediately
     * returns its solidified counterpart.
     * Note that this method should ideally consider only the specific direction passed in.
     */
    @Override
    protected BlockState updateShape(BlockState p_221477_, LevelReader p_221478_, ScheduledTickAccess p_221479_, BlockPos p_221480_, Direction p_221481_, BlockPos p_221482_, BlockState p_221483_, net.minecraft.util.RandomSource p_221484_) {
        if (p_221477_.getValue(WATERLOGGED)) {
            p_221479_.scheduleTick(p_221480_, Fluids.WATER, Fluids.WATER.getTickDelay(p_221478_));
        }

        return p_221481_ == Direction.UP && !p_221477_.canSurvive(p_221478_, p_221480_) ? Blocks.AIR.defaultBlockState() : super.updateShape(p_221477_, p_221478_, p_221479_, p_221480_, p_221481_, p_221482_, p_221483_, p_221484_);
    }

    public FluidState getFluidState(BlockState p_221494_) {
        return p_221494_.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(p_221494_);
    }

    /**
     * Performs a random tick on a block.
     */
    public void randomTick(BlockState p_221488_, ServerLevel p_221489_, BlockPos p_221490_, RandomSource p_221491_) {
        if (!isHanging(p_221488_)) {
            if (p_221491_.nextInt(7) == 0) {
                this.advanceTree(p_221489_, p_221490_, p_221488_, p_221491_);
            }

        } else {
            if (!isFullyGrown(p_221488_)) {
                p_221489_.setBlock(p_221490_, p_221488_.cycle(AGE), 2);
            }

        }
    }

    /**
     * @return whether bonemeal can be used on this block
     */
    public boolean isValidBonemealTarget(BlockGetter p_221458_, BlockPos p_221459_, BlockState p_221460_, BonemealSource source) {
        return !isHanging(p_221460_) || !isFullyGrown(p_221460_);
    }

    public boolean isBonemealSuccess(Level p_221463_, RandomSource p_221464_, BlockPos p_221465_, BlockState p_221466_, BonemealSource source) {
        return isHanging(p_221466_) ? !isFullyGrown(p_221466_) : super.isBonemealSuccess(p_221463_, p_221464_, p_221465_, p_221466_, source);
    }

    public void performBonemeal(ServerLevel p_221451_, RandomSource p_221452_, BlockPos p_221453_, BlockState p_221454_, BonemealSource source) {
        if (isHanging(p_221454_) && !isFullyGrown(p_221454_)) {
            p_221451_.setBlock(p_221453_, p_221454_.cycle(AGE), 2);
        } else {
            super.performBonemeal(p_221451_, p_221452_, p_221453_, p_221454_, source);
        }

    }

    private static boolean isHanging(BlockState p_221500_) {
        return p_221500_.getValue(HANGING);
    }

    private static boolean isFullyGrown(BlockState p_221502_) {
        return p_221502_.getValue(AGE) == 4;
    }

    /** 葉の下に付く、実ったばかりの状態 */
    public static BlockState newHangingState(Block fruitBlock) {
        return fruitBlock.defaultBlockState().setValue(HANGING, Boolean.valueOf(true)).setValue(AGE, Integer.valueOf(0));
    }

    protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        int i = pState.getValue(AGE);
        boolean flag = i == 3; if (i > 3) {
            int j = 1 + pLevel.getRandom().nextInt(1);
            popResource(pLevel, pPos, new ItemStack(this.fruit.get(), j + (flag ? 1 : 0)));
            pLevel.playSound((Player)null, pPos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + pLevel.getRandom().nextFloat() * 0.4F);
            BlockState blockstate = pState.setValue(AGE, Integer.valueOf(0));
            pLevel.setBlock(pPos, blockstate, 2);
            pLevel.gameEvent(GameEvent.BLOCK_CHANGE, pPos, GameEvent.Context.of(pPlayer, blockstate));
            return InteractionResult.SUCCESS;
        } else {
            return super.useWithoutItem(pState, pLevel, pPos, pPlayer, pHit);
        }
    }
}
