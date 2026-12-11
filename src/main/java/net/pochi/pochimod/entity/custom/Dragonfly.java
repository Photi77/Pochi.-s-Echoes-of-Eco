package net.pochi.pochimod.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.entity.custom.base.RestingFlyer;

/** トンボ。休んだり飛んだりは {@link RestingFlyer}。クモ・チョウ・セミ・ハチを狩る */
public class Dragonfly extends RestingFlyer {

    public Dragonfly(EntityType<? extends Dragonfly> type, Level level) {
        super(type, level);
    }

    @Override
    protected String animationPrefix() {
        return "animation.dragonfly";
    }

    @Override
    protected double verticalDrag() {
        return 0.5D;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Spider.class, false));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Butterfly.class, false));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Cicada.class, false));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Bee.class, false));
    }
}
