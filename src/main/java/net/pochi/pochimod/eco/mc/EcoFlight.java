package net.pochi.pochimod.eco.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ai.EcoPerchFavor;
import net.pochi.pochimod.entity.Individuality;
import net.pochi.pochimod.eco.core.Forage;
import net.pochi.pochimod.eco.core.Traits;
import net.pochi.pochimod.entity.ai.BankClimb;
import net.pochi.pochimod.entity.ai.EcoFlyControl;
import net.pochi.pochimod.entity.custom.base.RestingFlyer;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.function.Predicate;

/**
 * 飛ぶ動物の体の動かし方（{@link EcoGoal} が使う）。新しい AI で動いている間だけ、飛ぶ移動に切り替える。
 * 飛び回る・木にとまる・高い所へ逃げる・空から襲う・水に飛び込む。
 */
final class EcoFlight {
    /** とまる場所。point は足を置く点、support は支えているブロック */
    private record Perch(Vec3 point, BlockPos support) {}

    private final PathfinderMob mob;
    private final Traits traits;
    private final Random random;
    /** 地面を歩かない虫（とまると動かなくなる） */
    private final boolean flutters;

    private PathNavigation oldNavigation;
    private MoveControl<?> oldControl;
    private EcoFlyControl control;

    @Nullable private Perch perch;
    private int nextSearch, nextRoost;
    /** 水に飛び込んでいる時間と、次に飛び込めるとき（tick） */
    private int plungeTicks, nextPlunge;
    /** 幹や花につかまっている最後の tick */
    private int clingTick = -100;

    EcoFlight(PathfinderMob mob, Traits traits, Random random) {
        this.mob = mob;
        this.traits = traits;
        this.random = random;
        this.flutters = traits.walkRange() <= 0;
    }

    void start() {
        this.mob.getNavigation().stop();
        this.oldNavigation = this.mob.navigation;
        this.oldControl = this.mob.moveControl;
        FlyingPathNavigation nav = new FlyingPathNavigation(this.mob, this.mob.level());
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setRequiredPathLength(32);
        this.control = new EcoFlyControl(this.mob, this.traits.airSpeed() * Individuality.speedFactor(this.mob), this.traits.walkRange());
        this.mob.navigation = nav;
        this.mob.moveControl = this.control;
    }

    void stop() {
        if (this.control != null) {
            this.mob.navigation = this.oldNavigation;
            this.mob.moveControl = this.oldControl;
            this.mob.setNoGravity(false);
            this.control = null;
        }
    }

    void setPower(double power) {
        this.control.setPower(power);
    }

    boolean flutters() {
        return this.flutters;
    }

    private boolean resting() {
        return this.mob instanceof RestingFlyer f && f.isResting();
    }

    /** 海の鳥が、水面に浮いているか */
    boolean floating() {
        return this.traits.plunges() && this.mob.isInWater() && !this.mob.isEyeInFluid(FluidTags.WATER);
    }

    /** 飛んでいるか（水に落ちて、上がろうとしているときも含む） */
    boolean airborne() {
        return !this.mob.onGround() && !this.resting() && !this.floating() && !this.mob.isPassenger()
                && this.mob.tickCount - this.clingTick > 2;
    }

    /** 地面の動物の手が届かない所にいるか */
    static boolean outOfReach(LivingEntity flyer, LivingEntity ground) {
        double up = flyer.getY() - ground.getY();
        boolean flying = !flyer.onGround() && !(flyer instanceof RestingFlyer f && f.isResting());
        return up > 2.5 + ground.getBbHeight() || (flying && up > 1.5);
    }

    /** もう飛び込めるか */
    boolean canPlunge() {
        return this.traits.plunges() && this.mob.tickCount >= this.nextPlunge;
    }

    /** 毎 tick：水に落ちたときに浮く。とまっている虫は、支えが無くなったら飛び立つ */
    void tick(boolean plunging) {
        if (this.mob.isInWater() && !plunging) {
            Vec3 v = this.mob.getDeltaMovement();
            boolean under = this.mob.isEyeInFluid(FluidTags.WATER);
            this.mob.setDeltaMovement(v.x, under ? Math.min(0.3, v.y + 0.06) : this.traits.plunges() ? v.y * 0.6 + 0.02 : Math.max(v.y, 0.12), v.z);
        }
        if (this.mob instanceof RestingFlyer f && f.isResting() && this.mob.tickCount % 10 == 0
                && (this.perch == null || !this.holds(this.perch) || this.perch.point.distanceToSqr(this.mob.position()) > 2)) {
            f.setResting(false);
            this.perch = null;
        }
    }

    // ---- 飛び回る ----

    /** flock は、いっしょに飛んでいる仲間（いなければ null） */
    void fly(@Nullable PathfinderMob flock) {
        this.control.takeOff(10);
        this.perch = null; // 次にとまるときは、その時いる所から選び直す
        if (!this.mob.getNavigation().isDone() || this.mob.tickCount < this.nextSearch) {
            return;
        }
        this.nextSearch = this.mob.tickCount + 4;
        BlockPos base = this.mob.blockPosition();
        BlockPos joined = flock != null ? flock.getNavigation().getTargetPos() : null;
        boolean weak = this.traits.wings() < 10;
        int range = this.flutters ? 7 : weak ? 8 : 14;
        for (int i = 0; i < 6; i++) {
            BlockPos to;
            if (joined != null && i < 3 && joined.distSqr(base) < 24 * 24) {
                to = joined.offset(this.random.nextInt(5) - 2, this.random.nextInt(3) - 1, this.random.nextInt(5) - 2);
            } else {
                // 前の方へ。ときどき大きく向きを変える
                double a = Math.toRadians(this.mob.getYRot() + 90) + this.random.nextGaussian() * (i == 0 ? 0.7 : 1.5);
                double r = range * (0.5 + 0.5 * this.random.nextDouble());
                int x = base.getX() + (int) Math.round(Math.cos(a) * r), z = base.getZ() + (int) Math.round(Math.sin(a) * r);
                int up = this.flutters || weak ? 1 + this.random.nextInt(3) : 3 + this.random.nextInt(7);
                int y = Math.clamp(this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + up, base.getY() - 8, base.getY() + 8);
                to = new BlockPos(x, y, z);
            }
            if (this.isAir(to) && this.mob.getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 1.0)) {
                return;
            }
        }
    }

    private boolean isAir(BlockPos pos) {
        return this.mob.level().isLoaded(pos) && this.mob.level().getBlockState(pos).isAir();
    }

    // ---- とまる ----

    /** とまる場所を見つけて、とまる。もうとまっていれば何もしない */
    void perch() {
        if (this.mob.isInWater()) {
            if (this.mob.isEyeInFluid(FluidTags.WATER)) {
                return; // まず水面へ（tick が持ち上げる）
            }
            this.control.takeOff(20);
        }
        if (!this.airborne()) {
            this.settleDown();
            return;
        }
        if (this.perch != null && !this.holds(this.perch)) {
            this.perch = null;
        }
        if (this.perch == null) {
            if (this.mob.tickCount >= this.nextSearch) {
                this.perch = this.findPerch(false);
                this.nextSearch = this.mob.tickCount + 10;
                if (this.perch != null) {
                    this.mob.getNavigation().stop();
                }
            }
            if (this.perch == null) {
                this.fly(null); // 見つかるまで飛び続ける
                return;
            }
        }
        this.goToPerch();
    }

    private void goToPerch() {
        Vec3 p = this.perch.point;
        double d = p.distanceTo(this.mob.position());
        if (d < 2.5) {
            this.mob.getNavigation().stop();
            if (this.flutters && d < 0.35) {
                this.mob.setDeltaMovement(Vec3.ZERO);
                this.setResting();
                return;
            }
            this.descend(p, 0.7);
        } else if (this.mob.getNavigation().isDone()) {
            BlockPos near = BlockPos.containing(p);
            if (!this.mob.getNavigation().moveTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5, 1.0)) {
                this.perch = null;
            }
        }
    }

    /** 足場の真上まで来たら、力を抜いて降りる（浮いたままだと、地面に着いたことにならない） */
    private void descend(Vec3 to, double speed) {
        double dx = to.x - this.mob.getX(), dz = to.z - this.mob.getZ(), up = this.mob.getY() - to.y;
        if (dx * dx + dz * dz < 0.12 && up > -0.1 && up < 0.6) {
            Vec3 v = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(v.x * 0.3, Math.min(v.y, -0.08), v.z * 0.3);
        } else {
            this.control.setWantedPosition(to.x, to.y + 0.1, to.z, speed);
        }
    }

    /** 眠る前に、近くに高い木があればそこへ移る（地面で眠らない） */
    void roost() {
        if (!this.flutters && this.mob.onGround() && this.mob.tickCount >= this.nextRoost && !this.traits.plunges()
                && !isBranch(this.mob.level().getBlockState(this.mob.getOnPos()))) {
            this.nextRoost = this.mob.tickCount + 200;
            Perch high = this.findPerch(true);
            if (high != null) {
                this.perch = high;
                this.control.takeOff(100);
            }
        }
        if (this.perch != null && (this.airborne() || this.mob.tickCount < this.nextRoost - 100) && this.holds(this.perch)
                && this.perch.point.distanceToSqr(this.mob.position()) > 2) {
            this.goToPerch();
        } else if (this.airborne()) {
            this.perch();
        } else {
            this.settleDown();
        }
    }

    private void settleDown() {
        this.mob.getNavigation().stop();
        if (this.flutters && !(this.mob instanceof RestingFlyer) && this.mob.tickCount - this.clingTick <= 2 && !this.mob.onGround()) {
            this.setResting(); // つかまったままでいる
            return;
        }
        if (this.flutters && this.mob.onGround() && !this.resting() && this.traits.forage() != Forage.BARK) {
            this.perch = new Perch(this.mob.position(), this.mob.getOnPos());
            this.setResting();
        }
    }

    private void setResting() {
        if (this.mob instanceof RestingFlyer f) {
            f.setResting(true);
        } else {
            // 休む姿勢の無い虫（ショウジョウバエ）は、その場につかまる
            this.mob.setDeltaMovement(Vec3.ZERO);
            this.clingTick = this.mob.tickCount;
        }
    }

    private static boolean isBranch(BlockState s) {
        return s.getBlock() instanceof LeavesBlock || s.is(BlockTags.LOGS) || s.is(BlockTags.FENCES);
    }

    private boolean holds(Perch p) {
        BlockState s = this.mob.level().getBlockState(p.support);
        return s.is(BlockTags.FLOWERS) || !s.getCollisionShape(this.mob.level(), p.support).isEmpty();
    }

    @Nullable
    private Perch findPerch(boolean high) {
        Level level = this.mob.level();
        BlockPos base = this.mob.blockPosition();
        if (this.flutters && this.traits.forage() == Forage.BARK) {
            // セミは幹の横にとまる
            BlockPos log = closest(base, 9, 6, p -> level.getBlockState(p).is(BlockTags.LOGS) && this.openSide(p) != null);
            if (log != null) {
                Direction side = this.openSide(log);
                double off = 0.5 + this.mob.getBbWidth() / 2 + 0.02;
                return new Perch(Vec3.atCenterOf(log).add(side.getStepX() * off, -0.3, side.getStepZ() * off), log);
            }
        }
        Perch best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        BlockPos favored = this.mob instanceof EcoPerchFavor f ? f.favoredSpot() : null;
        int favorRange = favored != null ? ((EcoPerchFavor) this.mob).favoredRange() : 0;
        for (int i = 0; i < 14; i++) {
            // 近くにとまりたい場所があれば、半分はその周りから探す
            BlockPos around = favored != null && i % 2 == 1 ? favored : base;
            int r = around == base ? 10 : favorRange;
            int x = around.getX() + this.random.nextInt(2 * r + 1) - r, z = around.getZ() + this.random.nextInt(2 * r + 1) - r;
            BlockPos pos = this.topOf(x, z, base.getY() + 6, base.getY() - 16);
            if (pos == null) {
                continue;
            }
            BlockState s = level.getBlockState(pos);
            boolean flower = s.is(BlockTags.FLOWERS);
            if (high && (!isBranch(s) || pos.getY() < base.getY() + 2)) {
                continue;
            }
            double top = flower ? 0.55 : s.getCollisionShape(level, pos).max(Direction.Axis.Y);
            double score = (isBranch(s) ? 8 : flower ? 10 : 0) + 0.4 * (pos.getY() - base.getY()) - 0.6 * Math.sqrt(pos.distSqr(base)) + 3 * this.random.nextDouble();
            if (favored != null && Math.sqrt(pos.distSqr(favored)) <= favorRange) {
                score += 6 + 0.6 * Math.sqrt(pos.distSqr(base)); // 遠くても、この場所の近くを選ぶ（遠さで減る分を戻す）
            }
            if (score > bestScore) {
                bestScore = score;
                best = new Perch(new Vec3(x + 0.5, pos.getY() + top, z + 0.5), pos);
            }
        }
        return best;
    }

    /** 近い順に見て、はじめに合うブロック */
    @Nullable
    static BlockPos closest(BlockPos base, int range, int height, Predicate<BlockPos> test) {
        for (BlockPos p : BlockPos.withinManhattan(base, range)) {
            if (Math.abs(p.getY() - base.getY()) <= height && test.test(p)) {
                return p.immutable();
            }
        }
        return null;
    }

    /** その列を上から見て、はじめにとまれるブロック（虫は花にもとまる）。水に当たれば null */
    @Nullable
    private BlockPos topOf(int x, int z, int from, int to) {
        Level level = this.mob.level();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, from, z);
        if (!level.isLoaded(pos)) {
            return null;
        }
        for (int y = from; y >= to; y--) {
            BlockState s = level.getBlockState(pos.setY(y));
            if (s.isAir()) {
                continue;
            }
            if (!s.getFluidState().isEmpty()) {
                return null;
            }
            if (this.flutters && s.is(BlockTags.FLOWERS)) {
                return pos.immutable();
            }
            if (!s.getCollisionShape(level, pos).isEmpty() && this.isAir(pos.above()) && this.isAir(pos.above(2))) {
                return pos.immutable();
            }
        }
        return null;
    }

    /** 幹の、空いている横の面 */
    @Nullable
    private Direction openSide(BlockPos log) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (this.isAir(log.relative(d))) {
                return d;
            }
        }
        return null;
    }

    // ---- 逃げる ----

    /** 怖い相手から離れた、高い所（できれば木の上）へ飛ぶ。着いても近くにいれば、次の場所へ */
    void flee(Vec3 from, double speed) {
        if (!this.mob.getNavigation().isDone()) {
            this.control.takeOff(10);
            return;
        }
        if (this.mob.onGround() && this.mob.getY() - from.y > 4 && this.mob.position().distanceTo(from) > 5) {
            return; // もう手の届かない所にいる
        }
        this.flyAway(from, speed);
    }

    /** 旅立つ：もといた所から離れる方へ、飛び続ける */
    void leave(Vec3 from) {
        if (!this.mob.getNavigation().isDone()) {
            this.control.takeOff(10);
            return;
        }
        this.flyAway(from, 1.1);
    }

    private void flyAway(Vec3 from, double speed) {
        this.perch = null;
        if (this.mob.tickCount < this.nextSearch) {
            return;
        }
        this.nextSearch = this.mob.tickCount + 5;
        Vec3 away = this.mob.position().subtract(from).multiply(1, 0, 1);
        double dir = away.lengthSqr() > 1.0E-4 ? Math.atan2(away.z, away.x) : this.random.nextDouble() * Math.PI * 2;
        int range = this.flutters || this.traits.wings() < 10 ? 8 : 14;
        BlockPos base = this.mob.blockPosition(), best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        Level level = this.mob.level();
        for (int i = 0; i < 12; i++) {
            double a = dir + (this.random.nextDouble() - 0.5) * Math.PI * 0.9, r = range * (0.6 + 0.4 * this.random.nextDouble());
            int x = base.getX() + (int) Math.round(Math.cos(a) * r), z = base.getZ() + (int) Math.round(Math.sin(a) * r);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            boolean branch = isBranch(level.getBlockState(new BlockPos(x, y - 1, z))) && Math.abs(y - base.getY()) <= 12;
            if (!branch) {
                y = Math.clamp(y + 3 + this.random.nextInt(4), base.getY() - 4, base.getY() + 8);
            }
            BlockPos to = new BlockPos(x, y, z);
            double score = (branch ? 8 : 0) + 0.6 * (y - base.getY()) + 3 * this.random.nextDouble();
            if (score > bestScore && this.isAir(to)) {
                best = to;
                bestScore = score;
            }
        }
        this.control.takeOff(40);
        if (best == null || !this.mob.getNavigation().moveTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, speed)) {
            this.control.setWantedPosition(this.mob.getX() + Math.cos(dir), this.mob.getY() + 1.5, this.mob.getZ() + Math.sin(dir), speed);
        }
    }

    // ---- 襲う・食べる ----

    /** 獲物を追う。近ければまっすぐ飛びかかり、一度たたいたら舞い上がって、もう一度急降下する */
    void chase(LivingEntity target, double speed, int cooldown) {
        this.control.takeOff(20);
        if (cooldown > 6 && !this.flutters) {
            this.mob.getNavigation().stop();
            this.control.setWantedPosition(target.getX() + this.random.nextGaussian(), target.getY() + 4, target.getZ() + this.random.nextGaussian(), speed);
            return;
        }
        if (this.mob.distanceTo(target) < 6 && this.mob.hasLineOfSight(target)) {
            this.mob.getNavigation().stop();
            this.control.setWantedPosition(target.getX(), target.getY(0.4), target.getZ(), speed);
        } else if (this.mob.getNavigation().isDone() || this.mob.tickCount % 10 == 0) {
            this.mob.getNavigation().moveTo(target, speed);
        }
    }

    /** 魚の真上まで飛び、飛び込む。あきらめたら false */
    boolean plunge(LivingEntity fish) {
        this.control.takeOff(20);
        if (this.mob.isEyeInFluid(FluidTags.WATER)) {
            if (++this.plungeTicks > 50) {
                return false;
            }
            this.mob.getNavigation().stop();
            this.control.setWantedPosition(fish.getX(), fish.getY(0.3), fish.getZ(), 1.3);
            return true;
        }
        BlockPos surface = BankClimb.surfaceAbove(this.mob.level(), fish.blockPosition());
        if (surface == null || fish.getY() < surface.getY() - 6) {
            return false; // 上がふさがっているか、深すぎる
        }
        double dx = fish.getX() - this.mob.getX(), dz = fish.getZ() - this.mob.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        double height = this.mob.getY() - surface.getY();
        if ((flat < 1.2 + 0.4 * height && height > 2.5) || (flat < 3 && this.plungeTicks > 0)) {
            if (++this.plungeTicks > 100) {
                return false;
            }
            this.mob.getNavigation().stop();
            this.control.setWantedPosition(fish.getX(), fish.getY(), fish.getZ(), 1.8); // 急降下
        } else if (flat < 8) {
            this.plungeTicks = 0;
            this.mob.getNavigation().stop();
            this.control.setWantedPosition(fish.getX(), surface.getY() + 6, fish.getZ(), 1.3);
        } else if (this.mob.getNavigation().isDone() || this.mob.tickCount % 10 == 0) {
            this.plungeTicks = 0;
            this.mob.getNavigation().moveTo(fish.getX(), surface.getY() + 6, fish.getZ(), 1.2);
        }
        return true;
    }

    void endPlunge() {
        this.plungeTicks = 0;
        this.nextPlunge = this.mob.tickCount + 100;
    }

    /** food のそばへ行く。食べられる所に着いたら true（幹や葉や花には、つかまったまま食べる） */
    boolean reachFood(BlockPos food) {
        BlockState state = this.mob.level().getBlockState(food);
        boolean flower = state.is(BlockTags.FLOWERS);
        boolean ground = !flower && !isBranch(state);
        Vec3 spot;
        if (ground || (state.getBlock() instanceof LeavesBlock && this.isAir(food.above()))) {
            spot = Vec3.atBottomCenterOf(food.above());
        } else if (flower) {
            spot = Vec3.atBottomCenterOf(food).add(0, 0.6, 0);
        } else {
            Direction side = this.openSide(food);
            if (side == null) {
                return false;
            }
            double off = 0.5 + this.mob.getBbWidth() / 2 + 0.05;
            spot = Vec3.atBottomCenterOf(food).add(side.getStepX() * off, 0.1, side.getStepZ() * off);
        }
        double d = spot.distanceTo(this.mob.position());
        if (this.mob.onGround() && d < 1.3) {
            this.mob.getNavigation().stop();
            return true;
        }
        if (d < 2) {
            this.mob.getNavigation().stop();
            if (this.mob.onGround()) {
                this.control.takeOff(5);
            }
            if (ground) {
                this.descend(spot, 0.6);
                return false;
            }
            this.control.setWantedPosition(spot.x, spot.y, spot.z, 0.6);
            if (d < 0.5) {
                this.clingTick = this.mob.tickCount;
                return true;
            }
            return false;
        }
        if (this.mob.getNavigation().isDone() || this.mob.tickCount % 20 == 0) {
            BlockPos near = BlockPos.containing(spot);
            this.mob.getNavigation().moveTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5, 1.0);
        }
        return false;
    }
}
