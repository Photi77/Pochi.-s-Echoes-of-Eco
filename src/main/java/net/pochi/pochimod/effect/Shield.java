package net.pochi.pochimod.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.List;

/**
 * シールドフィールド。周り（約3ブロック）に近づいたものを押し返す。
 * 落ちているアイテムと経験値は押し返さない（拾えなくならないように）。
 */
public class Shield extends MobEffect {

    private static final double RADIUS_SQR = 10.0D;

    protected Shield(MobEffectCategory p_19451_, int p_19452_) {
        super(p_19451_, p_19452_);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity owner, int amplifier) {
        List<Entity> list = level.getEntities(owner, owner.getBoundingBox().inflate(4.0D),
                e -> !(e instanceof ItemEntity) && !(e instanceof ExperienceOrb)
                        && !e.isPassengerOfSameVehicle(owner)
                        && owner.distanceToSqr(e) < RADIUS_SQR);
        for (Entity entity : list) {
            level.sendParticles(ParticleTypes.GLOW_SQUID_INK,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    3, 0.2, 0.2, 0.2, 0);
            entity.setDeltaMovement(
                    (entity.getX() - owner.getX()) * 0.1,
                    (entity.getY() - owner.getY()) * 0.1,
                    (entity.getZ() - owner.getZ()) * 0.1);
            entity.syncVelocity = true;
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return true;
    }
}
