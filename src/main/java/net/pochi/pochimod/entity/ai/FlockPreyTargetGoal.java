package net.pochi.pochimod.entity.ai;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * 群れを考慮した優先度付き獲物ターゲッティングゴール。
 *
 * <p>20tick ごとにターゲットがいない場合のみ最良の獲物を探索し、
 * {@code mob.setTarget()} にセットするパッシブゴール。
 * フラグなし → 他の MOVE/LOOK ゴールと干渉しない。</p>
 *
 * <h3>機能</h3>
 * <ol>
 *   <li><b>群れ抑止</b>：候補獲物数が {@code deterrenceThreshold} 以上なら攻撃しない</li>
 *   <li><b>優先ターゲット</b>
 *     <ul>
 *       <li>低HP → 優先（スコア低）</li>
 *       <li>子供（{@code isBaby()==true}）→ 強く優先</li>
 *       <li>群れから孤立（周囲の仲間が少ない）→ 優先</li>
 *     </ul>
 *   </li>
 * </ol>
 *
 * <h3>使用例（HarpyEagle）</h3>
 * <pre>{@code
 * // 視野20ブロック内にYakushimaMouse が3体以上いたら攻撃しない
 * // 単独・負傷・子供を優先して狙う（孤立判定半径6ブロック）
 * this.targetSelector.addGoal(6,
 *     new FlockPreyTargetGoal<>(this, YakushimaMouse.class, 20.0, 3, 6.0));
 * }</pre>
 */
public class FlockPreyTargetGoal<T extends LivingEntity> extends Goal {

    private final Mob mob;
    private final Class<T> preyClass;
    private final double searchRadius;
    /** この数以上の獲物が周囲にいたら攻撃しない（0=抑止なし） */
    private final int deterrenceThreshold;
    /** 獲物の孤立度を判定する半径 */
    private final double isolationCheckRadius;

    private int ticksSinceCheck = 0;

    /**
     * @param mob                   捕食者エンティティ
     * @param preyClass             獲物のクラス
     * @param searchRadius          検索半径（ブロック）
     * @param deterrenceThreshold   この数以上の獲物が周囲にいたら攻撃しない（0=無効）
     * @param isolationCheckRadius  孤立判定半径（小さいほど孤立していると判断しやすい）
     */
    public FlockPreyTargetGoal(Mob mob, Class<T> preyClass,
                               double searchRadius,
                               int deterrenceThreshold,
                               double isolationCheckRadius) {
        this.mob                  = mob;
        this.preyClass            = preyClass;
        this.searchRadius         = searchRadius;
        this.deterrenceThreshold  = deterrenceThreshold;
        this.isolationCheckRadius = isolationCheckRadius;
        // フラグなし: パッシブゴール（MOVE/LOOKゴールと干渉しない）
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    /**
     * 20tick に1回、かつターゲットがいない時のみチェック。
     */
    @Override
    public boolean canUse() {
        if (++ticksSinceCheck < 20) return false;
        ticksSinceCheck = 0;
        // すでに生きているターゲットがある場合は不要
        return mob.getTarget() == null || !mob.getTarget().isAlive();
    }

    /** 一発動作: start でターゲットをセットしたら即終了 */
    @Override
    public boolean canContinueToUse() { return false; }

    @Override
    public void start() {
        mob.setTarget(findBestPrey());
    }

    // ── 獲物探索 ─────────────────────────────────────────────────────────────

    @Nullable
    private LivingEntity findBestPrey() {
        List<T> candidates = mob.level().getEntitiesOfClass(
                preyClass,
                mob.getBoundingBox().inflate(searchRadius, 4.0, searchRadius),
                e -> e.isAlive()
                        && !e.isInvisible()
                        && mob.getSensing().hasLineOfSight(e)
        );

        if (candidates.isEmpty()) return null;

        // 群れ抑止: 候補数がしきい値以上なら攻撃しない
        if (deterrenceThreshold > 0 && candidates.size() >= deterrenceThreshold) return null;

        // スコア最小（＝最も狙いやすい）個体を選択
        return candidates.stream()
                .min(Comparator.comparingDouble(this::preyScore))
                .orElse(null);
    }

    /**
     * スコアが低いほど狙いやすい獲物。
     * <ul>
     *   <li>-5〜0: HP割合による減点（低HPほど優先）</li>
     *   <li>-10  : 子供ボーナス</li>
     *   <li>+2n  : 周囲の仲間数（多いほど狙われにくい）</li>
     * </ul>
     */
    private double preyScore(T prey) {
        double score = 0;

        // ① 低HPほど優先
        score -= (1.0 - prey.getHealth() / prey.getMaxHealth()) * 5.0;

        // ② 子供は最優先
        if (prey instanceof AgeableMob ageable && ageable.isBaby()) {
            score -= 10.0;
        }

        // ③ 孤立度: 周囲の仲間が少ないほど優先
        long nearbyFriends = mob.level().getEntitiesOfClass(
                preyClass,
                prey.getBoundingBox().inflate(isolationCheckRadius),
                e -> e != prey && e.isAlive()
        ).size();
        score += nearbyFriends * 2.0;

        return score;
    }
}
