package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.config.HermitCrabConfig;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.entity.custom.HermitCrab.BlockBehavior;
import net.pochi.pochimod.entity.projectile.DeltaMovementBlockEntity;

import java.util.EnumSet;

public class HermitCrabGravityAttackGoal extends Goal {

    private final HermitCrab hermitCrab;
    private int cooldown = 0;
    private static final int COOLDOWN_TICKS = 120;
    private static final double ATTACK_RANGE_SQ = 20.0 * 20.0;

    public HermitCrabGravityAttackGoal(HermitCrab hermitCrab) {
        this.hermitCrab = hermitCrab;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HermitCrabConfig.ENABLE_BLOCK_ATTACKS.get()) return false;
        if (!HermitCrabConfig.ENABLE_GRAVITY_ATTACK.get()) return false;
        if (hermitCrab.isTame()) return false;
        if (cooldown > 0) { cooldown--; return false; }
        BlockState carried = hermitCrab.getCarriedBlock();
        if (carried == null) return false;
        BlockBehavior behavior = BlockBehavior.of(carried);
        if (behavior != BlockBehavior.ANVIL && behavior != BlockBehavior.OBSIDIAN) return false;
        if (behavior == BlockBehavior.OBSIDIAN && !HermitCrabConfig.ENABLE_OBSIDIAN_ATTACK.get()) return false;
        LivingEntity target = hermitCrab.getTarget();
        if (target == null || !target.isAlive()) return false;
        return hermitCrab.distanceToSqr(target) <= ATTACK_RANGE_SQ;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (hermitCrab.level().isClientSide()) return;
        LivingEntity target = hermitCrab.getTarget();
        if (target == null) return;
        BlockState carried = hermitCrab.getCarriedBlock();
        if (carried == null) return;
        BlockBehavior behavior = BlockBehavior.of(carried);

        if (behavior == BlockBehavior.ANVIL) {
            // アンビルをターゲットの5ブロック上から落下させる
            BlockPos spawnPos = target.blockPosition().above(5);
            DeltaMovementBlockEntity anvil = new DeltaMovementBlockEntity(
                    hermitCrab.level(),
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    hermitCrab,
                    Blocks.ANVIL.defaultBlockState()
            );
            anvil.noPhysics = false;
            anvil.setDeltaMovement(0, -1.5, 0);
            anvil.dropItem = false;
            anvil.setHurtsEntities(6.0f, 40);
            hermitCrab.level().addFreshEntity(anvil);

        } else if (behavior == BlockBehavior.OBSIDIAN) {
            // ターゲットに耐性IIとノックバック耐性を付与（20秒）
            target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 400, 1, false, true, true));
            // KnockbackResistance はエフェクトではなく属性なので、タゲへの大ダメージで代替
            // 代わりにSlowness IIを付与してペナルティを与える
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 400, 1, false, true, true));
        }

        cooldown = COOLDOWN_TICKS;
    }
}
