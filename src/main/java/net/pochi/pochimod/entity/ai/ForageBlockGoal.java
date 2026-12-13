package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;

import javax.annotation.Nullable;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 決まったブロックを探して近づき、しばらく待ってから何かをする Goal。
 * シカがシナモンの皮を剥ぐ、スカンクが蜂の巣を荒らす、などの共通の流れ。
 *
 * <ul>
 *   <li>{@code target}：探す先のブロックか（MoveToBlockGoal#isValidTarget）</li>
 *   <li>{@code recheck}：着いたときに、まだそのブロックか（省略すると target と同じ）</li>
 *   <li>{@code waitTicks}：着いてから何かをするまでの tick。着いてから MoveToBlockGoal が打ち切るまで（1200〜3600 tick のランダム）より短くする</li>
 *   <li>{@code stepSound}：向かっている間、毎 tick この確率（既定 5%）で鳴らす音（null で鳴らさない）</li>
 *   <li>{@code meal}：食事でもあるか（新しい AI だけで使う）</li>
 *   <li>{@code resetWait}：何かをしたあと待ち時間を 0 に戻すか</li>
 * </ul>
 * mobGriefing が許されないときは何もしない。眠っている間は使わない。
 */
public class ForageBlockGoal extends MoveToBlockGoal implements EcoSkill {

    @FunctionalInterface
    public interface Action {
        void run(PathfinderMob mob, BlockState state, BlockPos pos);
    }

    private final Predicate<BlockState> target;
    private final Predicate<BlockState> recheck;
    private final int waitTicks;
    @Nullable
    private final SoundEvent stepSound;
    private final float stepChance;
    private final boolean resetWait;
    private final Action action;
    private final BooleanSupplier meal;
    private final BiPredicate<LevelReader, BlockPos> where;
    private int timesDone;
    protected int ticksWaited;

    private ForageBlockGoal(Builder b, double speed, int range, int verticalRange) {
        super(b.mob, speed, range, verticalRange);
        this.target = b.target;
        this.recheck = b.recheck != null ? b.recheck : b.target;
        this.waitTicks = b.waitTicks;
        this.stepSound = b.stepSound;
        this.stepChance = b.stepChance;
        this.resetWait = b.resetWait;
        this.action = b.action;
        this.meal = b.meal;
        this.where = b.where;
    }

    public static Builder builder(PathfinderMob mob) {
        return new Builder(mob);
    }

    @Override
    public double acceptedDistance() {
        return 5.0D;
    }

    @Override
    public boolean shouldRecalculatePath() {
        return this.tryTicks % 100 == 0;
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return this.target.test(level.getBlockState(pos)) && this.where.test(level, pos);
    }

    @Override
    public void tick() {
        if (this.isReachedTarget()) {
            if (this.ticksWaited >= this.waitTicks) {
                this.onReachedTarget();
            } else {
                ++this.ticksWaited;
            }
        } else if (this.stepSound != null && this.mob.getRandom().nextFloat() < this.stepChance) {
            this.mob.playSound(this.stepSound, 1.0F, 1.0F);
        }
        super.tick();
    }

    @Override
    public boolean isMeal() {
        return this.meal.getAsBoolean();
    }

    @Override
    public void searchNow() {
        this.nextStartTick = 0;
    }

    @Override
    public int timesDone() {
        return this.timesDone;
    }

    protected void onReachedTarget() {
        if (NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent((ServerLevel) this.mob.level(), this.mob)).canGrief()) {
            BlockState state = this.mob.level().getBlockState(this.blockPos);
            if (this.recheck.test(state)) {
                this.action.run(this.mob, state, this.blockPos);
                this.timesDone++;
                if (this.resetWait) {
                    this.ticksWaited = 0;
                }
            }
        }
    }

    @Override
    public boolean canUse() {
        return !this.mob.isSleeping() && super.canUse();
    }

    @Override
    public void start() {
        this.ticksWaited = 0;
        super.start();
    }

    /**
     * 手が空いていれば 1 個を口（メインハンド）に持たせ、残りをブロックの位置に落とす。
     * 落とす数は (count - 持たせた 1 個) × perCount。
     * item は持たせるときと落とすときに別々に呼ぶ（毎回ちがう物を選べる）。
     */
    public static void holdOrDrop(PathfinderMob mob, BlockPos pos, Supplier<Item> item, int count, int perCount) {
        if (mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item.get()));
            --count;
        }
        if (count > 0) {
            Block.popResource(mob.level(), pos, new ItemStack(item.get(), count * perCount));
        }
    }

    public static void holdOrDrop(PathfinderMob mob, BlockPos pos, Supplier<Item> item, int count) {
        holdOrDrop(mob, pos, item, count, 1);
    }

    public static final class Builder {
        private final PathfinderMob mob;
        private Predicate<BlockState> target = s -> false;
        @Nullable
        private Predicate<BlockState> recheck;
        private int waitTicks = 40;
        @Nullable
        private SoundEvent stepSound;
        private float stepChance = 0.05F;
        private boolean resetWait;
        private BooleanSupplier meal = () -> false;
        private BiPredicate<LevelReader, BlockPos> where = (level, pos) -> true;
        private Action action = (m, s, p) -> {};

        private Builder(PathfinderMob mob) {
            this.mob = mob;
        }

        public Builder target(Predicate<BlockState> target) {
            this.target = target;
            return this;
        }

        public Builder recheck(Predicate<BlockState> recheck) {
            this.recheck = recheck;
            return this;
        }

        public Builder waitTicks(int ticks) {
            this.waitTicks = ticks;
            return this;
        }

        public Builder stepSound(SoundEvent sound) {
            this.stepSound = sound;
            return this;
        }

        public Builder stepSound(SoundEvent sound, float chance) {
            this.stepSound = sound;
            this.stepChance = chance;
            return this;
        }

        public Builder resetWait() {
            this.resetWait = true;
            return this;
        }

        /** 食事でもある（新しい AI では、お腹がすいたときに行う） */
        public Builder meal() {
            return this.meal(() -> true);
        }

        /** そのときによって、食事になるか決まる */
        public Builder meal(BooleanSupplier meal) {
            this.meal = meal;
            return this;
        }

        /** target に加えて、周りも見て決める条件（自然の木か など） */
        public Builder where(BiPredicate<LevelReader, BlockPos> where) {
            this.where = where;
            return this;
        }

        public Builder action(Action action) {
            this.action = action;
            return this;
        }

        public ForageBlockGoal build(double speed, int range, int verticalRange) {
            return new ForageBlockGoal(this, speed, range, verticalRange);
        }
    }
}
