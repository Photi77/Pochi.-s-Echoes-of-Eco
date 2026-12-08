package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HermitCrabRenderState extends LivingEntityRenderState {
    @Nullable
    public BlockState carriedBlock;
    public net.pochi.pochimod.entity.custom.HermitCrabVariant variant = net.pochi.pochimod.entity.custom.HermitCrabVariant.SAND;
}
