package net.pochi.pochimod.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * Boidアルゴリズムによる群れAIゴール（改良版）。
 *
 * <h3>移動方式</h3>
 * <ul>
 *   <li>LAND / FlyingMoveControl: {@code MoveControl.setWantedPosition()} → 自然な歩行・飛行アニメーション</li>
 *   <li>AERIAL（虫など独自飛行）/ AQUATIC: {@code setDeltaMovement()} を lerp で補間 → 滑らかな加速・減速</li>
 * </ul>
 *
 * <h3>主要機能</h3>
 * <ul>
 *   <li>Personality enum でBoid重みプリセット選択</li>
 *   <li>urgency 変数: 通常=1.0 / プレイヤー逃避=1.5 / 捕食者逃避=2.0 → 速度変化で感情表現</li>
 *   <li>視線変化が大きい時だけ LookControl 更新 → 視線ガタつき抑制</li>
 *   <li>{@link #requireNeighbors(boolean)}: 仲間がいる時だけ群れモードに入る（単独時は別Goalに委ねる）</li>
 *   <li>{@link #lerpFactor(double)}: 独自移動システム持ちエンティティへの影響度調整</li>
 *   <li>{@link #getFlockSize}: 捕食者ゴールからの群れサイズ照会用static メソッド</li>
 *   <li>{@link #enableLeader()}: リーダー選出システム（将来拡張用、デフォルトOFF）</li>
 * </ul>
 */
public class FlockGoal<T extends Mob> extends Goal {

    // ── Personality: Boid重みプリセット ───────────────────────────────────────

    public enum Personality {
        /** 臆病：密集して安全確保 */
        TIMID(1.5f, 1.2f, 1.0f),
        /** 標準 */
        NORMAL(1.8f, 1.0f, 0.7f),
        /** 大胆：個人行動寄り */
        BOLD(2.0f, 0.8f, 0.4f),
        /** 社交的：整列・結合を強化 */
        SOCIAL(1.5f, 1.5f, 1.2f);

        final float wSep, wAlign, wCoh;
        Personality(float s, float a, float c) { wSep = s; wAlign = a; wCoh = c; }
    }

    // ── FlockType: 移動軸制御 ─────────────────────────────────────────────────

    public enum FlockType {
        /** 空中（鳥・虫）: Y軸自由 */
        AERIAL,
        /** 水中（魚）: Y軸自由 */
        AQUATIC,
        /** 地上: Y軸力を0にクランプ、重力に任せる */
        LAND
    }

    // lerp係数（デフォルト）
    private static final double LERP_DEFAULT = 0.12;
    private static final double LERP_FLEE    = 0.22;

    // ── Fields ───────────────────────────────────────────────────────────────

    private final T mob;
    private final Class<T> flockClass;
    private final double perceptionRadius;
    private final double separationRadius;
    private final double maxSpeed;
    private final float  playerFleeRadius;
    private final float  weightSeparation;
    private final float  weightAlignment;
    private final float  weightCohesion;
    private final FlockType flockType;
    private final List<Class<? extends Mob>> predatorClasses;
    private final float  predatorFleeRadius;

    /** FlyingMoveControl を持つか（構築時に判定） */
    private final boolean useFlyingControl;

    /** setDeltaMovement lerp の強さ（0.01〜0.25程度）*/
    private final double lerpFactor;

    /** trueの場合：仲間がいるか逃げるときのみ canUse()=true */
    private final boolean requireNeighbors;

    // リーダーシステム（デフォルト無効）
    private final boolean leaderEnabled;
    private UUID leaderUUID = null;
    private static final int LEADER_INTERVAL = 200; // 10秒

    // 5-tick 近隣キャッシュ
    private List<T> cachedNeighbors = List.of();
    private int tickCounter = 0;

    // スムーズ視線（前tick方向）
    private double prevDirX = 0, prevDirZ = 0;

    // Per-entity 持続ウォンダー（Boid力に加算して個体ランダム変動を付与）
    private Vec3 wanderDir    = Vec3.ZERO;   // 現在の漂い方向（毎tick lerpで追従）
    private Vec3 wanderTarget = Vec3.ZERO;   // 次の漂い目標
    private int  wanderTimer  = 0;
    private int  wanderInterval = 30;        // コンストラクタでエンティティIDに応じてずらす

    // ── Constructor (private → Builder使用) ──────────────────────────────────

    private FlockGoal(
            T mob, Class<T> flockClass,
            double perceptionRadius, double maxSpeed,
            float playerFleeRadius, Personality personality,
            FlockType flockType,
            List<Class<? extends Mob>> predatorClasses, float predatorFleeRadius,
            double lerpFactor, boolean requireNeighbors, boolean leaderEnabled
    ) {
        this.mob              = mob;
        this.flockClass       = flockClass;
        this.perceptionRadius = perceptionRadius;
        this.separationRadius = perceptionRadius * 0.4;
        this.maxSpeed         = maxSpeed;
        this.playerFleeRadius = playerFleeRadius;
        this.weightSeparation = personality.wSep;
        this.weightAlignment  = personality.wAlign;
        this.weightCohesion   = personality.wCoh;
        this.flockType        = flockType;
        this.predatorClasses  = predatorClasses;
        this.predatorFleeRadius = predatorFleeRadius;
        this.lerpFactor       = lerpFactor;
        this.requireNeighbors = requireNeighbors;
        this.leaderEnabled    = leaderEnabled;
        this.useFlyingControl = mob.getMoveControl() instanceof FlyingMoveControl;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        // IDでウォンダー周期をずらす（群れが一斉に同じ方向に変わらないように）
        this.wanderInterval = 20 + (mob.getId() % 40);
        // 初期方向をランダムに設定（起動直後の全エンティティが同一方向にならないように）
        this.wanderTarget = new Vec3(
                mob.getRandom().nextGaussian() * 0.5,
                (flockType == FlockType.LAND ? 0.0 : mob.getRandom().nextGaussian() * 0.15),
                mob.getRandom().nextGaussian() * 0.5
        );
    }

    // ── Goal lifecycle ────────────────────────────────────────────────────────

    @Override
    public boolean canUse() {
        if (requireNeighbors) {
            // 仲間がいる、またはいま逃げている場合のみ有効
            return !cachedNeighbors.isEmpty()
                    || calcPredatorFlee().lengthSqr() > 1.0E-6
                    || calcPlayerFlee().lengthSqr() > 1.0E-6;
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        tickCounter++;

        // ── ウォンダー方向を滑らかに更新 ──
        wanderTimer++;
        if (wanderTimer >= wanderInterval) {
            wanderTimer = 0;
            wanderInterval = 20 + mob.getRandom().nextInt(40); // 次の間隔は 20~59 ticks でランダム
            wanderTarget = new Vec3(
                    mob.getRandom().nextGaussian() * 0.5,
                    (flockType == FlockType.LAND ? 0.0 : (mob.getRandom().nextDouble() - 0.5) * 0.3),
                    mob.getRandom().nextGaussian() * 0.5
            );
        }
        // 毎tick lerpで wanderTarget に徐々に近づく（0.05 ≒ 約30tick でほぼ到達）
        wanderDir = new Vec3(
                Mth.lerp(0.05, wanderDir.x, wanderTarget.x),
                Mth.lerp(0.05, wanderDir.y, wanderTarget.y),
                Mth.lerp(0.05, wanderDir.z, wanderTarget.z)
        );

        // 5tick ごとにキャッシュ更新（IDでずらして群れ全体の同期を防ぐ）
        if ((tickCounter + mob.getId()) % 5 == 0) {
            cachedNeighbors = mob.level().getEntitiesOfClass(
                    flockClass,
                    mob.getBoundingBox().inflate(perceptionRadius),
                    e -> e != mob && e.isAlive()
            );
            // リーダー更新（200tick周期）
            if (leaderEnabled && tickCounter % LEADER_INTERVAL == 0) {
                electLeader(cachedNeighbors);
            }
        }

        List<T> neighbors = cachedNeighbors;

        // ── 逃避ベクトル ──
        Vec3 predFlee  = calcPredatorFlee();
        Vec3 playerFlee = calcPlayerFlee();
        boolean hasPred   = predFlee.lengthSqr()   > 1.0E-6;
        boolean hasPlayer = playerFlee.lengthSqr()  > 1.0E-6;

        // ── 緊急度（urgency）: 速度変化で感情を表現 ──
        // 1.0=通常歩行 / 1.5=プレイヤーから逃げる / 2.0=捕食者から全力逃走
        double urgency;
        if      (hasPred)             urgency = 2.0;
        else if (hasPlayer)           urgency = 1.5;
        else if (neighbors.isEmpty()) urgency = 0.7;   // 単独でゆっくり
        else                          urgency = 1.0;

        // ── Boid方向ベクトル算出 ──
        Vec3 boidDir;
        if (hasPred) {
            // 捕食者から全力逃走（最優先）
            boidDir = predFlee.normalize();

        } else if (hasPlayer) {
            // プレイヤー逃避 + 群れへ軽く寄る（捕食者から連帯感）
            Vec3 coh = neighbors.isEmpty() ? Vec3.ZERO : calcCohesion(neighbors).scale(0.3);
            Vec3 combined = playerFlee.add(coh);
            boidDir = combined.lengthSqr() > 1.0E-6 ? combined.normalize() : playerFlee.normalize();

        } else if (!neighbors.isEmpty()) {
            // 通常Boid（分離・整列・結合 + 個体ランダム変動）
            Vec3 sep   = calcSeparation(neighbors).scale(weightSeparation);
            Vec3 align = calcAlignment(neighbors).scale(weightAlignment);
            Vec3 coh   = calcCohesion(neighbors).scale(weightCohesion);
            Vec3 wand  = wanderDir.scale(0.35);  // 個体ランダム変動（Boid 合力に加算）
            Vec3 raw   = sep.add(align).add(coh).add(wand);
            boidDir = raw.lengthSqr() > 1.0E-6 ? raw.normalize() : Vec3.ZERO;

        } else {
            // 単独：持続ウォンダー方向へ
            boidDir = wanderDir.lengthSqr() > 1.0E-6 ? wanderDir.normalize() : Vec3.ZERO;
        }

        if (boidDir.lengthSqr() < 1.0E-6) return; // 停止状態（自然な停留）

        // LAND: Y軸方向の力を除去（重力に任せる）
        if (flockType == FlockType.LAND) {
            boidDir = new Vec3(boidDir.x, 0, boidDir.z);
            if (boidDir.lengthSqr() < 1.0E-6) return;
            boidDir = boidDir.normalize();
        }

        Vec3 desiredVelocity = boidDir.scale(maxSpeed * urgency);

        // ── 移動適用 ──
        applyMovement(desiredVelocity, urgency, hasPred || hasPlayer);

        // ── スムーズ視線更新 ──
        updateLook(desiredVelocity);
    }

    // ── 移動適用 ─────────────────────────────────────────────────────────────

    private void applyMovement(Vec3 desired, double urgency, boolean fleeing) {
        if (desired.lengthSqr() < 1.0E-6) return;

        if (flockType == FlockType.LAND) {
            // 地上: setWantedPosition → MoveControl が自然な歩行アニメーションで動く
            // lookAheadを緊急度に応じて伸ばす（逃げるときは先を見て走る）
            double lookAhead = 5.0 + urgency * 2.0;
            Vec3 t = mob.position().add(desired.normalize().scale(lookAhead));
            mob.getMoveControl().setWantedPosition(t.x, mob.getY(), t.z, urgency);

        } else if (useFlyingControl) {
            // FlyingAnimal: FlyingMoveControl が3D空間で滑らかに操舵
            double lookAhead = 4.0 + urgency;
            Vec3 t = mob.position().add(desired.normalize().scale(lookAhead));
            mob.getMoveControl().setWantedPosition(t.x, t.y, t.z, urgency);

        } else {
            // 虫・魚など独自飛行/遊泳: lerp で deltaMovement を補間
            // → 即時ジャンプせず、慣性的にじわじわ方向を変える
            double factor = fleeing ? LERP_FLEE : lerpFactor;
            Vec3 cur = mob.getDeltaMovement();
            double nx = Mth.lerp(factor, cur.x, desired.x);
            double ny = (flockType == FlockType.LAND)
                    ? cur.y   // LAND は Y を保持（重力維持）
                    : Mth.lerp(factor, cur.y, desired.y);
            double nz = Mth.lerp(factor, cur.z, desired.z);
            mob.setDeltaMovement(nx, ny, nz);
        }
    }

    // ── スムーズ視線 ──────────────────────────────────────────────────────────

    private void updateLook(Vec3 desired) {
        if (desired.horizontalDistanceSqr() < 1.0E-4) return;
        Vec3 dir = desired.normalize();

        // 水平方向の変化角が約8度以上のときのみ更新（cos8°≈0.990）
        double dot = dir.x * prevDirX + dir.z * prevDirZ;
        if (dot < 0.990 || (prevDirX == 0 && prevDirZ == 0)) {
            Vec3 lookAt = mob.position().add(dir.scale(5));
            mob.getLookControl().setLookAt(lookAt.x, lookAt.y + desired.y * 4, lookAt.z);
            prevDirX = dir.x;
            prevDirZ = dir.z;
        }
    }

    // ── Boidルール ────────────────────────────────────────────────────────────

    /** Rule 1: 分離（近すぎる仲間から離れる） */
    private Vec3 calcSeparation(List<T> neighbors) {
        Vec3 steer = Vec3.ZERO;
        int cnt = 0;
        for (T n : neighbors) {
            double d = mob.distanceTo(n);
            if (d > 0 && d < separationRadius) {
                steer = steer.add(mob.position().subtract(n.position()).normalize().scale(1.0 / d));
                cnt++;
            }
        }
        return cnt > 0 ? steer.scale(1.0 / cnt) : Vec3.ZERO;
    }

    /** Rule 2: 整列（仲間の平均移動方向に合わせる） */
    private Vec3 calcAlignment(List<T> neighbors) {
        Vec3 avg = Vec3.ZERO;
        for (T n : neighbors) avg = avg.add(n.getDeltaMovement());
        return avg.scale(1.0 / neighbors.size());
    }

    /** Rule 3: 結合（仲間の重心、またはリーダーへ向かう） */
    private Vec3 calcCohesion(List<T> neighbors) {
        // リーダーモード: リーダー個体へ向かう
        if (leaderEnabled && leaderUUID != null) {
            for (T n : neighbors) {
                if (leaderUUID.equals(n.getUUID())) {
                    Vec3 toward = n.position().subtract(mob.position());
                    double d = toward.length();
                    return d < 1.0E-4 ? Vec3.ZERO
                            : toward.normalize().scale(Math.min(d * 0.05, 0.5));
                }
            }
        }
        // デフォルト: 重心へ
        Vec3 center = Vec3.ZERO;
        for (T n : neighbors) center = center.add(n.position());
        center = center.scale(1.0 / neighbors.size());
        Vec3 toward = center.subtract(mob.position());
        double d = toward.length();
        return d < 1.0E-4 ? Vec3.ZERO
                : toward.normalize().scale(Math.min(d * 0.05, 0.5));
    }

    // ── 逃避 ─────────────────────────────────────────────────────────────────

    private Vec3 calcPlayerFlee() {
        if (playerFleeRadius <= 0) return Vec3.ZERO;
        Player p = mob.level().getNearestPlayer(mob, playerFleeRadius);
        if (p == null) return Vec3.ZERO;
        double d = mob.distanceTo(p);
        if (d < 1.0E-4) return Vec3.ZERO;
        return mob.position().subtract(p.position()).normalize()
                .scale((playerFleeRadius - d) / playerFleeRadius);
    }

    private Vec3 calcPredatorFlee() {
        if (predatorClasses.isEmpty() || predatorFleeRadius <= 0) return Vec3.ZERO;
        Vec3 flee = Vec3.ZERO;
        for (Class<? extends Mob> cls : predatorClasses) {
            @SuppressWarnings("unchecked") Class<Mob> cast = (Class<Mob>) cls;
            for (Mob pred : mob.level().getEntitiesOfClass(
                    cast, mob.getBoundingBox().inflate(predatorFleeRadius),
                    e -> e.isAlive())) {
                double d = mob.distanceTo(pred);
                if (d < 1.0E-4 || d >= predatorFleeRadius) continue;
                flee = flee.add(mob.position().subtract(pred.position()).normalize()
                        .scale((predatorFleeRadius - d) / predatorFleeRadius));
            }
        }
        return flee;
    }

    // ── リーダー選出 ──────────────────────────────────────────────────────────

    /** 最大体力を持つ成体をリーダーに選出（将来のゴリラ等への拡張用） */
    private void electLeader(List<T> neighbors) {
        if (neighbors.isEmpty()) { leaderUUID = null; return; }
        T leader = neighbors.stream()
                .filter(e -> !(e instanceof AgeableMob a) || !a.isBaby())
                .max(Comparator.comparingDouble(Mob::getMaxHealth))
                .orElse(null);
        leaderUUID = leader != null ? leader.getUUID() : null;
    }

    // ── Public utility ────────────────────────────────────────────────────────

    /**
     * 指定Mobの周囲にいる同種の数を返す。
     * 捕食者ゴール（{@link PackHuntGoal}, {@link FlockPreyTargetGoal}）の群れ抑止チェックに使用。
     */
    @SuppressWarnings("unchecked")
    public static <T extends Mob> int getFlockSize(Mob mob, Class<T> flockClass, double radius) {
        return mob.level().getEntitiesOfClass(
                flockClass,
                mob.getBoundingBox().inflate(radius),
                e -> e != mob && e.isAlive()
        ).size();
    }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static class Builder<T extends Mob> {
        private final T mob;
        private final Class<T> flockClass;
        private double perceptionRadius = 10.0;
        private double maxSpeed         = 0.2;
        private float  playerFleeRadius = 0f;
        private Personality personality = Personality.NORMAL;
        private FlockType   flockType   = FlockType.AERIAL;
        private List<Class<? extends Mob>> predatorClasses = new ArrayList<>();
        private float  predatorFleeRadius = 0f;
        private double lerpFactor       = LERP_DEFAULT;
        private boolean requireNeighbors = false;
        private boolean leaderEnabled    = false;

        public Builder(T mob, Class<T> flockClass) {
            this.mob       = mob;
            this.flockClass = flockClass;
        }

        public Builder<T> perceptionRadius(double r)  { perceptionRadius  = r;  return this; }
        public Builder<T> maxSpeed(double s)           { maxSpeed          = s;  return this; }
        public Builder<T> playerFleeRadius(float r)    { playerFleeRadius  = r;  return this; }
        public Builder<T> personality(Personality p)   { personality       = p;  return this; }
        public Builder<T> flockType(FlockType t)       { flockType         = t;  return this; }

        /**
         * 捕食者クラスと検知半径を設定。
         * 指定クラスのエンティティが radius 内に入ったら全力逃走。
         */
        public Builder<T> predators(List<Class<? extends Mob>> classes, float radius) {
            predatorClasses   = new ArrayList<>(classes);
            predatorFleeRadius = radius;
            return this;
        }

        /**
         * deltaMovement lerp 係数を設定（デフォルト 0.12）。
         * 独自移動システムを持つエンティティ（Dragonflyなど）には低め（0.04〜0.06）を設定する。
         */
        public Builder<T> lerpFactor(double f) { lerpFactor = f; return this; }

        /**
         * trueにすると、仲間が周囲にいる時・逃避時のみゴールを有効化。
         * 単独時は他のMovementゴール（WanderGoalなど）に動きを委ねられる。
         */
        public Builder<T> requireNeighbors(boolean b) { requireNeighbors = b; return this; }

        /**
         * リーダー選出システムを有効化（将来のゴリラ・象などへの拡張用）。
         * 有効時、最大HPの成体がリーダーとなり結合の向かう先がリーダーになる。
         */
        public Builder<T> enableLeader() { leaderEnabled = true; return this; }

        public FlockGoal<T> build() {
            return new FlockGoal<>(mob, flockClass, perceptionRadius, maxSpeed,
                    playerFleeRadius, personality, flockType,
                    predatorClasses, predatorFleeRadius,
                    lerpFactor, requireNeighbors, leaderEnabled);
        }
    }
}
