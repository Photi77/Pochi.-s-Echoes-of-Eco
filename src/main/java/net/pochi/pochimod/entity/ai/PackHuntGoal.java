package net.pochi.pochimod.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

/**
 * 肉食動物用パック狩りゴール。
 *
 * <p>5tick ごとに周囲の同種エンティティを検索し、
 * 仲間の誰かがターゲットを持っていれば自分も同じターゲットをセットする。
 * 1体が獲物を発見した瞬間、周囲の仲間も一斉に同じ獲物を追う。</p>
 *
 * <h3>群れ抑止（Herd Deterrence）</h3>
 * <p>{@link #withDeterrence(int, double)} を設定すると、
 * 獲物の周囲に同種が {@code threshold} 体以上いる場合はターゲットに加えない。
 * 大群を前にした捕食者が攻撃を諦める自然な行動を再現する。</p>
 */
public class PackHuntGoal<T extends PathfinderMob> extends Goal {

    private final T mob;
    private final Class<T> packClass;
    private final double rallyRadius;

    // 群れ抑止設定（0=無効）
    private int    deterrenceThreshold = 0;
    private double deterrenceRadius    = 8.0;

    private int tickCounter = 0;

    public PackHuntGoal(T mob, Class<T> packClass, double rallyRadius) {
        this.mob        = mob;
        this.packClass  = packClass;
        this.rallyRadius = rallyRadius;
        // MOVE フラグなし：既存 MeleeAttackGoal と干渉させない
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    /**
     * 群れ抑止を設定する。
     * @param threshold 獲物の周囲にこの数以上の仲間がいたら攻撃を見送る
     * @param radius    仲間をカウントする半径
     */
    public PackHuntGoal<T> withDeterrence(int threshold, double radius) {
        this.deterrenceThreshold = threshold;
        this.deterrenceRadius    = radius;
        return this;
    }

    @Override
    public boolean canUse() { return mob.isAlive(); }

    @Override
    public boolean canContinueToUse() { return mob.isAlive(); }

    @Override
    public void tick() {
        tickCounter++;
        if (tickCounter % 5 != 0) return;

        // すでにターゲットがあれば不要
        if (mob.getTarget() != null && mob.getTarget().isAlive()) return;

        List<T> packMates = mob.level().getEntitiesOfClass(
                packClass,
                mob.getBoundingBox().inflate(rallyRadius),
                e -> e != mob && e.isAlive()
        );

        for (T mate : packMates) {
            LivingEntity target = mate.getTarget();
            if (target == null || !target.isAlive()) continue;

            // 群れ抑止チェック：獲物の周囲に同種が多ければ見送る
            if (deterrenceThreshold > 0) {
                @SuppressWarnings("unchecked")
                long flockSize = mob.level().getEntitiesOfClass(
                        (Class<Mob>) target.getClass(),
                        target.getBoundingBox().inflate(deterrenceRadius),
                        e -> e != target && e.isAlive()
                ).size();
                if (flockSize >= deterrenceThreshold) continue;
            }

            mob.setTarget(target);
            return;
        }
    }
}
