package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.config.HermitCrabConfig;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.entity.custom.HermitCrab.BlockBehavior;
import net.pochi.pochimod.entity.projectile.DeltaMovementBlockEntity;

import java.util.EnumSet;
import java.util.List;

public class HermitCrabGroundEffectGoal extends Goal {

    private final HermitCrab hermitCrab;
    private int cooldown = 0;
    private static final int COOLDOWN_TICKS = 60;
    private static final int RADIUS = 2;
    private static final double TRIGGER_RANGE_SQ = 5.0 * 5.0;

    public HermitCrabGroundEffectGoal(HermitCrab hermitCrab) {
        this.hermitCrab = hermitCrab;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HermitCrabConfig.ENABLE_BLOCK_ATTACKS.get()) return false;
        if (hermitCrab.isTame()) return false;
        if (cooldown > 0) { cooldown--; return false; }
        BlockState carried = hermitCrab.getCarriedBlock();
        if (carried == null) return false;
        BlockBehavior behavior = BlockBehavior.of(carried);
        switch (behavior) {
            case MAGMA:
                if (!HermitCrabConfig.ENABLE_MAGMA_ATTACK.get()) return false;
                break;
            case FIRE:
                if (!HermitCrabConfig.ENABLE_FIRE_ATTACK.get()) return false;
                break;
            case SAND_GRAVEL:
                if (!HermitCrabConfig.ENABLE_SAND_ATTACK.get()) return false;
                break;
            case CACTUS:
                if (!HermitCrabConfig.ENABLE_CACTUS_ATTACK.get()) return false;
                break;
            default:
                return false;
        }
        LivingEntity target = hermitCrab.getTarget();
        if (target == null || !target.isAlive()) return false;
        return hermitCrab.distanceToSqr(target) <= TRIGGER_RANGE_SQ;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (hermitCrab.level().isClientSide()) return;
        BlockState carried = hermitCrab.getCarriedBlock();
        if (carried == null) return;
        BlockBehavior behavior = BlockBehavior.of(carried);

        BlockPos center = hermitCrab.blockPosition();

        switch (behavior) {
            case MAGMA -> {
                // 周囲をマグマブロックに変換
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        BlockPos pos = center.offset(dx, 0, dz);
                        BlockState existing = hermitCrab.level().getBlockState(pos);
                        if (!existing.isAir() && existing.isSolid()) {
                            hermitCrab.level().setBlock(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
                        }
                    }
                }
            }
            case FIRE -> {
                // 周囲に火を置く
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        BlockPos groundPos = center.offset(dx, 0, dz);
                        BlockPos firePos = groundPos.above();
                        BlockState ground = hermitCrab.level().getBlockState(groundPos);
                        BlockState airAbove = hermitCrab.level().getBlockState(firePos);
                        if (ground.isSolid() && airAbove.isAir()) {
                            hermitCrab.level().setBlock(firePos, Blocks.FIRE.defaultBlockState(), 3);
                        }
                    }
                }
            }
            case SAND_GRAVEL -> {
                // 上空からグラベルを落下させる
                BlockState fallingState = carried;
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        BlockPos spawnPos = center.offset(dx, 6, dz);
                        DeltaMovementBlockEntity falling = new DeltaMovementBlockEntity(
                                hermitCrab.level(),
                                spawnPos.getX() + 0.5,
                                spawnPos.getY(),
                                spawnPos.getZ() + 0.5,
                                null,
                                fallingState
                        );
                        falling.noPhysics = false;
                        falling.setDeltaMovement(0, -0.5, 0);
                        hermitCrab.level().addFreshEntity(falling);
                    }
                }
            }
            case CACTUS -> {
                // 周囲のエンティティにダメージ
                List<LivingEntity> nearby = hermitCrab.level().getEntitiesOfClass(
                        LivingEntity.class,
                        hermitCrab.getBoundingBox().inflate(RADIUS),
                        e -> e != hermitCrab && e.isAlive()
                );
                for (LivingEntity entity : nearby) {
                    entity.hurt(hermitCrab.damageSources().cactus(), 2.0F);
                }
            }
            default -> {}
        }

        cooldown = COOLDOWN_TICKS;
    }
}
