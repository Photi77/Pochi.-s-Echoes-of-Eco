package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HermitCrabRenderState extends LivingEntityRenderState {
    @Nullable
    public BlockState carriedBlock;
    /** 背中のブロックの見た目（26.1 から描く前に BlockModelResolver で用意する） */
    public final net.minecraft.client.renderer.block.BlockModelRenderState carriedModel = new net.minecraft.client.renderer.block.BlockModelRenderState();
    public net.pochi.pochimod.entity.custom.HermitCrabVariant variant = net.pochi.pochimod.entity.custom.HermitCrabVariant.SAND;
}
