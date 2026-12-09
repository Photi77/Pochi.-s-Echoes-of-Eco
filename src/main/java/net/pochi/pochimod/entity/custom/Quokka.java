package net.pochi.pochimod.entity.custom;
import net.pochi.pochimod.sound.VanillaSounds;

import net.pochi.pochimod.entity.custom.base.WalkingAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import org.jetbrains.annotations.Nullable;

public class Quokka extends WalkingAnimal {
    private int healCooldown = 0;

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.healCooldown > 0) this.healCooldown--;
    }

    public int eggTime = 600;
    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON,Items.WHEAT, ModItems.CABBAGE_LEAF.get());

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(Items.CARROT_ON_A_STICK), false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public Quokka(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }

    protected SoundEvent getAmbientSound() {
        return VanillaSounds.PIG_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_29502_) {
        return VanillaSounds.PIG_HURT;
    }

    protected SoundEvent getDeathSound() {
        return VanillaSounds.PIG_DEATH;
    }

    protected void playStepSound(BlockPos p_29492_, BlockState p_29493_) {
        this.playSound(VanillaSounds.PIG_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.QUOKKA.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public InteractionResult mobInteract(Player p_27584_, InteractionHand p_27585_) {
        // リンゴをもらうと笑顔で周りを少し回復する（リンゴは1個減る。30秒に1回）
        if (p_27584_.getMainHandItem().is(Items.APPLE) && this.healCooldown <= 0) {
            if (this.level().isClientSide()) return InteractionResult.SUCCESS;
            p_27584_.getMainHandItem().consume(1, p_27584_);
            this.healCooldown = 600;
            AreaEffectCloud areaeffectcloud = new AreaEffectCloud(p_27584_.level(), this.getX(), this.getY(), this.getZ());
            areaeffectcloud.setOwner(this);
            //areaeffectcloud.setParticle(ParticleTypes.HEART); // setParticle(SimpleParticleType) removed in 1.21.11
            areaeffectcloud.setRadius(3.0F);
            areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 40, 0));
            //areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 6));
            areaeffectcloud.setDuration(20); // 1回だけ効く
            areaeffectcloud.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(areaeffectcloud);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(p_27584_, p_27585_);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.CARROT);
    }

}