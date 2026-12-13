package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.ai.EcoSkill;
import net.pochi.pochimod.entity.custom.base.FlappingBird;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.*;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;

import javax.annotation.Nullable;
import java.util.Set;

import static net.minecraft.world.entity.animal.parrot.Parrot.imitateNearbyMobs;
import net.pochi.pochimod.entity.ai.TreePerchWanderGoal;

public class SparrowEntity extends FlappingBird implements GeoEntity {
    /** 26.2 で FlyingAnimal が無くなった代わり（空中で上下にも同じように動く）。 */

    private AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

    private static final Item POISONOUS_FOOD = Items.COOKIE;

    private static final Set<Item> TAME_FOOD = Sets.newHashSet(
            Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS,
            ModItems.ASPARAGUS_SEEDS.get(), ModItems.COLA_SEEDS.get(), ModItems.CABBAGE_SEEDS.get(), ModItems.MINT_SEEDS.get(),
            ModItems.RICE_SEEDS.get(), ModItems.TOMATO_SEEDS.get(),ModItems.CORN_SEEDS.get(),ModItems.ONION_SEEDS.get(),ModItems.GINGER_SEEDS.get(),
            ModItems.GREEN_PEPPER_SEEDS.get(),ModItems.PAPRIKA_SEEDS.get(),ModItems.EGGPLANT_SEEDS.get(),ModItems.WHITE_RADISH_SEEDS.get());

    private static final int VARIANTS = 5;

    protected BlockPos blockPos = BlockPos.ZERO;

    public SparrowEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }


    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0D, Ingredient.of(Items.WHEAT), false));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new TreePerchWanderGoal(this, 1.0D));
        //this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0D, 3.0F, 7.0F));
        this.goalSelector.addGoal(1, new SparrowEatWheatGoal((double)1.2F, 12, 1));
    }


    public void aiStep() {
        if (this.level().getRandom().nextInt(400) == 0) {
            imitateNearbyMobs(this.level(), this);
        }
        super.aiStep(); // 羽ばたきの計算は FlappingBird
    }


    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        if (TAME_FOOD.contains(itemstack.getItem())) {
            if (!pPlayer.getAbilities().instabuild) {
                itemstack.shrink(1);
            }

            if (!this.isSilent()) {
                this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.PARROT_EAT, this.getSoundSource(), 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
            }

            if (!this.level().isClientSide()) {
                if (this.random.nextInt(10) == 0 && !NeoForge.EVENT_BUS.post(new AnimalTameEvent(this, pPlayer)).isCanceled()) {
                    this.level().broadcastEntityEvent(this, (byte)7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte)6);
                }
            }

            return InteractionResult.SUCCESS;
        } else if (itemstack.is(POISONOUS_FOOD)) {
            if (!pPlayer.getAbilities().instabuild) {
                itemstack.shrink(1);
            }

            this.addEffect(new MobEffectInstance(MobEffects.POISON, 900));
            if (pPlayer.isCreative() || !this.isInvulnerable()) {
                this.hurt(this.damageSources().playerAttack(pPlayer), Float.MAX_VALUE);
            }

            return InteractionResult.SUCCESS;
        }  else {
            return super.mobInteract(pPlayer, pHand);
        }
    }



    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.SPARROW.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    private PlayState predicate(AnimationTest animationState) {
        if (animationState.isMoving() && this.onGround()) {
            animationState.controller().setAnimation(RawAnimation.begin().then("animation.sparrow.walk", LoopType.LOOP));
            return PlayState.CONTINUE;

        }else if(!this.onGround()){
            animationState.controller().setAnimation(RawAnimation.begin().then("animation.sparrow.fly", LoopType.LOOP));
            return PlayState.CONTINUE;

        }

        animationState.controller().setAnimation(RawAnimation.begin().then("animation.sparrow.walk", LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController("controller",
                0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }










    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.WHEAT_SEEDS);
    }

    public class SparrowEatWheatGoal extends MoveToBlockGoal implements EcoSkill {
        private static final int WAIT_TICKS = 40;
        protected int ticksWaited;

        public SparrowEatWheatGoal(double pSpeedModifier, int pSearchRange, int pVerticalSearchRange) {
            super(SparrowEntity.this, pSpeedModifier, pSearchRange, pVerticalSearchRange);
        }

        public double acceptedDistance() {
            return 2.0D;
        }

        public boolean shouldRecalculatePath() {
            return this.tryTicks % 100 == 0;
        }

        /**
         * Return true to set given position as destination
         */
        protected boolean isValidTarget(LevelReader pLevel, BlockPos pPos) {
            BlockState blockstate = pLevel.getBlockState(pPos);
            return blockstate.is(Blocks.WHEAT) && blockstate.getValue(CropBlock.AGE) >= 7;
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            if (this.isReachedTarget()) {
                if (this.ticksWaited >= 40) {
                    this.onReachedTarget();
                } else {
                    ++this.ticksWaited;
                }
            } else if (!this.isReachedTarget() && SparrowEntity.this.random.nextFloat() < 0.05F) {
                SparrowEntity.this.playSound(SoundEvents.FOX_SNIFF, 1.0F, 1.0F);
            }

            super.tick();
        }

        protected void onReachedTarget() {
            if (NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent((net.minecraft.server.level.ServerLevel)SparrowEntity.this.level(), SparrowEntity.this)).canGrief()) {
                BlockState blockstate = SparrowEntity.this.level().getBlockState(this.blockPos);
                if (blockstate.is(Blocks.WHEAT)) {
                    this.pickWheat(blockstate);
                }
            }
        }

        private void pickWheat(BlockState pState) {
            int i = pState.getValue(CropBlock.AGE);
            pState.setValue(CropBlock.AGE, Integer.valueOf(1));
            int j = 5 + SparrowEntity.this.level().getRandom().nextInt(10);
            ItemStack itemstack = SparrowEntity.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemstack.isEmpty()) {
                SparrowEntity.this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WHEAT));
                --j;
            }

            if (j > 0) {
                Block.popResource(SparrowEntity.this.level(), this.blockPos, new ItemStack(Items.WHEAT, j));
            }

            SparrowEntity.this.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0F, 1.0F);
            SparrowEntity.this.level().setBlock(this.blockPos, pState.setValue(CropBlock.AGE, Integer.valueOf(1)), 2);
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            return !SparrowEntity.this.isSleeping() && super.canUse();
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.ticksWaited = 0;
            super.start();
        }
    }
}


