package net.pochi.pochimod.world.feature.config;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockState;

/** 26.3 で無くなった BlockStateConfiguration の代わり（JSON は旧版と同じ "state"）。 */
public final class StateConfig {
    public static final MapCodec<StateConfig> CODEC = BlockState.CODEC.fieldOf("state").xmap(StateConfig::new, c -> c.state);

    public final BlockState state;

    public StateConfig(BlockState state) {
        this.state = state;
    }
}
