package net.pochi.pochimod.item.custom.armor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.item.ModItems;

/** 4部位そろえてジャンプを押すと、向いている方向へ飛び出し、周りの生き物を浮かせる */
public class DuraluminArmorItem extends Item implements ArmorEffect {

    public DuraluminArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isActive(ServerPlayer player, EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD && ModItems.DURALUMIN_ARMOR.isFullyWornBy(player);
    }

    @Override
    public void tick(ServerPlayer player, State state) {
        ServerLevel level = player.level();
        if (state.isJumpPressed()) {
            Vec3 look = player.getLookAngle();
            player.syncVelocity = true;
            player.setDeltaMovement(look.x * 2, 0.7, look.z * 2);
            state.effectTime = 20;
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS);
        }

        if (state.effectTime <= 0) return;
        state.effectTime--;

        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 20, 0, 0, 0, 1);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10))) {
            if (player.distanceToSqr(entity) < 5.0D && !(entity instanceof Player) && state.count-- <= 0) {
                entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100));
                state.count = 5;
            }
        }
    }
}
