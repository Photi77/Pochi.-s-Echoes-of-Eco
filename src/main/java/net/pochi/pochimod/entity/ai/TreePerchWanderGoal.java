package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * 鳥が飛び回り、ときどき近くの木（葉か原木の上の空いた所）にとまる Goal。
 * 水の中にいるときは陸へ向かう。バニラのオウムの飛び方と同じ。
 * もとは各鳥のクラスに SparrowWanderGoal として写してあった。
 */
public class TreePerchWanderGoal extends WaterAvoidingRandomFlyingGoal {

    public TreePerchWanderGoal(PathfinderMob mob, double speedModifier) {
        super(mob, speedModifier);
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        Vec3 vec3 = null;
        if (this.mob.isInWater()) {
            vec3 = LandRandomPos.getPos(this.mob, 15, 15);
        }
        if (this.mob.getRandom().nextFloat() >= this.probability) {
            vec3 = this.getTreePos();
        }
        return vec3 == null ? super.getPosition() : vec3;
    }

    @Nullable
    private Vec3 getTreePos() {
        BlockPos self = this.mob.blockPosition();
        BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(this.mob.getX() - 3.0D), Mth.floor(this.mob.getY() - 6.0D), Mth.floor(this.mob.getZ() - 3.0D),
                Mth.floor(this.mob.getX() + 3.0D), Mth.floor(this.mob.getY() + 6.0D), Mth.floor(this.mob.getZ() + 3.0D))) {
            if (!self.equals(pos)) {
                BlockState state = this.mob.level().getBlockState(below.setWithOffset(pos, Direction.DOWN));
                boolean perch = state.getBlock() instanceof LeavesBlock || state.is(BlockTags.LOGS);
                if (perch && this.mob.level().isEmptyBlock(pos) && this.mob.level().isEmptyBlock(above.setWithOffset(pos, Direction.UP))) {
                    return Vec3.atBottomCenterOf(pos);
                }
            }
        }
        return null;
    }
}
