package net.pochi.pochimod.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ModFlammableRotatedPillarBlock extends RotatedPillarBlock {
    @Nullable
    private final Supplier<? extends Block> stripped;

    /** 斧で皮をはげない原木（皮をはいだ後の原木など） */
    public ModFlammableRotatedPillarBlock(Properties pProperties) {
        this(pProperties, null);
    }

    /** @param stripped 斧で皮をはいだ後のブロック */
    public ModFlammableRotatedPillarBlock(Properties pProperties, @Nullable Supplier<? extends Block> stripped) {
        super(pProperties);
        this.stripped = stripped;
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return true;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility toolAction, boolean simulate) {
        if (this.stripped != null && context.getItemInHand().getItem() instanceof AxeItem) {
            return this.stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
        }

        return super.getToolModifiedState(state, context, toolAction, simulate);
    }
}
