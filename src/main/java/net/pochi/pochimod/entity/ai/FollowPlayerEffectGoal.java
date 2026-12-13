package net.pochi.pochimod.entity.ai;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * 10 ブロック以内のプレイヤーについて行き、効果（5 秒）をかける Goal。
 * 始めたときに 1 回、その後は毎 tick 1/6 の確率でかけ直す。16 ブロック離れたらやめる。
 * もとはバニラのイルカの DolphinSwimWithPlayerGoal を写したもの。
 */
public class FollowPlayerEffectGoal extends Goal implements EcoSkill {
    private final PathfinderMob mob;
    private final double speedModifier;
    private final Holder<MobEffect> effect;
    @Nullable
    private Player player;

    public FollowPlayerEffectGoal(PathfinderMob mob, double speedModifier, Holder<MobEffect> effect) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.effect = effect;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public int maxSkillTicks() {
        return 600;
    }

    @Override
    public boolean canUse() {
        this.player = this.mob.level().getNearestPlayer(this.mob, 10.0D);
        return this.player != null && this.mob.getTarget() != this.player;
    }

    @Override
    public boolean canContinueToUse() {
        return this.player != null && this.mob.distanceToSqr(this.player) < 256.0D;
    }

    @Override
    public void start() {
        this.player.addEffect(new MobEffectInstance(this.effect, 100), this.mob);
    }

    @Override
    public void stop() {
        this.player = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.player, (float) (this.mob.getMaxHeadYRot() + 20), (float) this.mob.getMaxHeadXRot());
        if (this.mob.distanceToSqr(this.player) < 6.25D) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(this.player, this.speedModifier);
        }
        if (this.player.level().getRandom().nextInt(6) == 0) {
            this.player.addEffect(new MobEffectInstance(this.effect, 100), this.mob);
        }
    }
}
