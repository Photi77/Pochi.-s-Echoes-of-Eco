package net.pochi.pochimod.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.config.HermitCrabConfig;
import net.pochi.pochimod.entity.custom.HermitCrab;

import java.util.EnumSet;

public class HermitCrabTNTGoal extends Goal {

    private final HermitCrab hermitCrab;
    private int cooldown = 0;
    private static final int COOLDOWN_TICKS = 80;
    private static final double ATTACK_RANGE_SQ = 12.0 * 12.0;

    public HermitCrabTNTGoal(HermitCrab hermitCrab) {
        this.hermitCrab = hermitCrab;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HermitCrabConfig.ENABLE_BLOCK_ATTACKS.get()) return false;
        if (!HermitCrabConfig.ENABLE_TNT_ATTACK.get()) return false;
        if (hermitCrab.isTame()) return false;
        if (cooldown > 0) { cooldown--; return false; }
        BlockState carried = hermitCrab.getCarriedBlock();
        if (carried == null || carried.getBlock() != Blocks.TNT) return false;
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
        LivingEntity target = hermitCrab.getTarget();
        if (target == null) return;
        if (hermitCrab.level().isClientSide()) return;

        // PrimedTnt を生成して投擲
        PrimedTnt tnt = new PrimedTnt(
                hermitCrab.level(),
                hermitCrab.getX(),
                hermitCrab.getY() + 0.5,
                hermitCrab.getZ(),
                hermitCrab
        );
        tnt.setFuse(40); // 2秒

        // 目標方向ベクトル
        Vec3 dir = target.position().subtract(hermitCrab.position()).normalize();
        double speed = 0.7;
        tnt.setDeltaMovement(dir.x * speed, dir.y * speed + 0.4, dir.z * speed);

        hermitCrab.level().addFreshEntity(tnt);

        // 投擲後、TNT消費
        hermitCrab.setCarriedBlock(null);
        cooldown = COOLDOWN_TICKS;
    }
}
