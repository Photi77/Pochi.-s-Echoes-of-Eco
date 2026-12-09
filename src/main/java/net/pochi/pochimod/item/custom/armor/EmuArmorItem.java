package net.pochi.pochimod.item.custom.armor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** 跳躍力が上がり、空中でもう一度だけジャンプできる */
public class EmuArmorItem extends Item implements ArmorEffect {
    private static final int EFFECT_DURATION = 40;

    public EmuArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void tick(ServerPlayer player, State state) {
        ServerLevel level = player.level();
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, EFFECT_DURATION));
        }

        if (player.onGround()) {
            state.count = 0;
        } else if (state.isJumpPressed() && state.count == 0) {
            Vec3 look = player.getLookAngle();
            player.syncVelocity = true;
            player.setDeltaMovement(look.x, 1.1, look.z);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS);
            state.effectTime = 5;
            state.count = 1;
        }

        if (state.effectTime > 0) {
            state.effectTime--;
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY(), player.getZ(), 20, 0, 0, 0, 1);
        }
    }
}
