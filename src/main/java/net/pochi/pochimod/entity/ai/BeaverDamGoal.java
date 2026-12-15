package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.pochi.pochimod.eco.core.DamPlan;
import net.pochi.pochimod.eco.mc.BeaverDams;
import net.pochi.pochimod.entity.custom.Beaver;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

/**
 * 近くの川にダムを作る・直す。原木は {@link Beaver} が自然の木を倒してためたもの、泥はその場で掘ったことにする。
 * 場所と形は {@link DamPlan}、計画の保存は {@link BeaverDams}。
 */
public class BeaverDamGoal extends Goal implements EcoSkill {
    /** 1 回に置く数、ブロック 1 つの間隔（この Goal の tick は 2 tick に 1 回）、届く距離 */
    private static final int SESSION = 10, PLACE_TIME = 10;
    /** 最初のこの回数は、上流に池ができる所だけを探す */
    private static final int POND_SEARCHES = 4;
    private static final double REACH = 4.0;

    private final Beaver beaver;
    private DamPlan plan;
    @Nullable private DamPlan.Cell next;
    private int wait, searchWait, searches, placed, work, stuck;

    public BeaverDamGoal(Beaver beaver) {
        this.beaver = beaver;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.beaver.isBaby() || --this.wait > 0) {
            return false;
        }
        this.wait = 20;
        ServerLevel level = (ServerLevel) this.beaver.level();
        if (!NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent(level, this.beaver)).canGrief()) {
            return false;
        }
        BeaverDams dams = BeaverDams.of(level);
        this.plan = dams.near(this.beaver.blockPosition());
        if (this.plan == null) {
            if (--this.searchWait > 0) {
                return false;
            }
            this.searchWait = 10;
            this.plan = dams.search(level, this.beaver.blockPosition(), this.beaver.getRandom(), this.searches++ < POND_SEARCHES);
        }
        this.next = this.plan != null ? this.choose(level) : null;
        return this.next != null;
    }

    /** 次に置くブロック。持っている材料で置けて、だれもいない所 */
    @Nullable
    private DamPlan.Cell choose(ServerLevel level) {
        if (!level.isLoaded(BeaverDams.center(this.plan))) {
            return null;
        }
        List<DamPlan.Cell> missing = BeaverDams.missing(level, this.plan);
        int y = missing.isEmpty() ? 0 : missing.get(0).y();
        for (DamPlan.Cell c : missing) {
            if (c.y() > y) {
                break; // 下の段ができるまで、上の段は置かない
            }
            if ((!c.log() || this.beaver.getLogs() > 0) && level.isUnobstructed(this.state(c), pos(c), CollisionContext.empty())) {
                return c;
            }
        }
        return null;
    }

    private static BlockPos pos(DamPlan.Cell c) {
        return new BlockPos(c.x(), c.y(), c.z());
    }

    private BlockState state(DamPlan.Cell c) {
        return c.log() ? Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, this.plan.alongX() ? Direction.Axis.X : Direction.Axis.Z)
                : Blocks.MUD.defaultBlockState();
    }

    @Override
    public boolean canContinueToUse() {
        return this.next != null && this.placed < SESSION;
    }

    @Override
    public void start() {
        this.placed = 0;
        this.work = 0;
        this.stuck = 0;
    }

    @Override
    public void stop() {
        this.next = null;
        this.wait = 100;
        this.beaver.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.next == null) {
            return;
        }
        ServerLevel level = (ServerLevel) this.beaver.level();
        BlockPos pos = pos(this.next);
        this.beaver.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (Vec3.atCenterOf(pos).distanceTo(this.beaver.position()) > REACH) {
            if (++this.stuck > 400) {
                BeaverDams.of(level).failed(this.plan);
                this.next = null;
                return;
            }
            if (this.beaver.getNavigation().isDone() || this.stuck % 20 == 0) {
                // ダムの列から 2 ブロック離れた水面へ（ちょうどその場所に入ると置けない）
                int side = (this.plan.alongX() ? this.beaver.getZ() >= pos.getZ() : this.beaver.getX() >= pos.getX()) ? 2 : -2;
                this.beaver.getNavigation().moveTo(pos.getX() + 0.5 + (this.plan.alongX() ? 0 : side), this.plan.surface(),
                        pos.getZ() + 0.5 + (this.plan.alongX() ? side : 0), 1.1);
            }
            return;
        }
        this.beaver.getNavigation().stop();
        if (++this.work < PLACE_TIME) {
            return;
        }
        this.work = 0;
        this.stuck = 0;
        BlockState state = this.state(this.next);
        if (level.getBlockState(pos).canBeReplaced() && level.isUnobstructed(state, pos, CollisionContext.empty())) {
            if (this.next.log()) {
                this.beaver.addLogs(-1);
            }
            level.setBlock(pos, state, 3);
            state.getSounds(level, pos, this.beaver).placeSound()
                    .ifPresent(s -> level.playSound(null, pos, s.value(), SoundSource.NEUTRAL, 1.0F, 0.8F));
            BeaverDams.of(level).worked(this.plan);
            this.placed++;
        }
        this.next = this.choose(level);
    }
}
