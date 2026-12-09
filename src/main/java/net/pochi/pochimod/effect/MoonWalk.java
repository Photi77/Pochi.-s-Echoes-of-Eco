package net.pochi.pochimod.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class MoonWalk extends MobEffect {

    protected MoonWalk(MobEffectCategory p_19451_, int p_19452_) {
        super(p_19451_, p_19452_);
    }

    @Override
    public boolean applyEffectTick(ServerLevel pLevel, LivingEntity pLivingEntity, int pAmplifier) {
        ServerLevel level = pLevel;
        Player player = (Player) pLivingEntity;

        if(!level.isClientSide()) {
            // サーバーの処理なので、キーの状態はクライアントから届いた入力で見る（押した瞬間だけ反応する）
            boolean held = player instanceof ServerPlayer serverPlayer && serverPlayer.getLastClientInput().jump();
            boolean pressed = held && !player.getPersistentData().getBooleanOr("jumpHeld", false);
            player.getPersistentData().putBoolean("jumpHeld", held);
            player.getPersistentData().putBoolean("jump", pressed && !player.onGround());
        }

        if (player.getPersistentData().getBooleanOr("jump", false)) {
            if(!level.isClientSide()) {
                player.syncVelocity = true;
                player.setDeltaMovement( player.getDeltaMovement().x + (player.getDeltaMovement().x + player.getLookAngle().x * 0.5) * 2, 0.8 ,
                        player.getDeltaMovement().z + (player.getDeltaMovement().z + player.getLookAngle().z * 0.5) * 2);
            }
        }

        return super.applyEffectTick(pLevel, pLivingEntity, pAmplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return true;
    }
}
