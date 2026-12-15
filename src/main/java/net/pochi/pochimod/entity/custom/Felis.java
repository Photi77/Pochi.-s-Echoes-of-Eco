package net.pochi.pochimod.entity.custom;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.pochi.pochimod.sound.VanillaSounds;

import net.pochi.pochimod.entity.custom.base.WalkingAnimal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.effect.ModEffects;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import org.jetbrains.annotations.Nullable;

import net.pochi.pochimod.entity.ai.FollowPlayerEffectGoal;

public class Felis extends WalkingAnimal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON,Items.WHEAT, ModItems.CABBAGE_LEAF.get());
    static final TargetingConditions SWIM_WITH_PLAYER_TARGETING = TargetingConditions.forNonCombat().range(10.0D).ignoreLineOfSight();

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new FollowPlayerEffectGoal(this, 1.0D, ModEffects.WATER_FLOW));
    }

    public Felis(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }

    protected SoundEvent getAmbientSound() {
        return VanillaSounds.CAT_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_29502_) {
        return VanillaSounds.CAT_HURT;
    }

    protected SoundEvent getDeathSound() {
        return VanillaSounds.CAT_DEATH;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.FELIS.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.HONEYCOMB);
    }

    /** 足音はブロックの音（WalkingAnimal の既定のブタの足音を使わない） */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        state.playStepSound(this.level(), pos, this, .15F, 1F);
    }
}
