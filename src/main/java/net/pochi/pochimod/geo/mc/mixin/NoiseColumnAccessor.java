package net.pochi.pochimod.geo.mc.mixin;

import java.util.BitSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The blocks of a noise column, to set air in it (NoiseColumn only sets solid and fluid). See GeoCells. */
@Mixin(NoiseColumn.class)
public interface NoiseColumnAccessor {
    @Accessor("blocks")
    BlockState[] pochimod$blocks();

    @Accessor("fluidUpdates")
    BitSet pochimod$fluidUpdates();
}
