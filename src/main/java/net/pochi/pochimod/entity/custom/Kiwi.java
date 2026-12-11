package net.pochi.pochimod.entity.custom;
import net.pochi.pochimod.sound.VanillaSounds;
import net.minecraft.world.entity.EntityTypes;

import net.pochi.pochimod.entity.custom.base.WalkingAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.pochi.pochimod.entity.ai.ForageBlockGoal;

public class Kiwi extends WalkingAnimal {

    /** キウイが草を掘って見つける物 */
    private static final List<Item> DIG_FINDS = List.of(
            Items.BONE,
            Items.SPIDER_EYE,
            Items.STRING,
            Items.ROTTEN_FLESH);

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON,Items.WHEAT, ModItems.CABBAGE_LEAF.get());

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(Items.CARROT_ON_A_STICK), false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.is(Blocks.GRASS_BLOCK))
                .waitTicks(60)
                .resetWait()
                .action((m, state, pos) -> {
                    // 草を掘って虫の落とし物（80%）、クモ（10%）、キウイの苗木（10%）
                    int j = 1 + m.level().getRandom().nextInt(2);
                    int ran = m.getRandom().nextInt(100);
                    if (ran >= 20) {
                        ForageBlockGoal.holdOrDrop(m, pos, () -> DIG_FINDS.get(m.getRandom().nextInt(DIG_FINDS.size())), j);
                    } else if (ran >= 10) {
                        Spider spider = EntityTypes.SPIDER.create((ServerLevel) m.level(), EntitySpawnReason.MOB_SUMMONED);
                        if (spider != null) {
                            spider.setPos(m.getX(), m.getY(), m.getZ());
                            m.level().addFreshEntity(spider);
                        }
                    } else {
                        ForageBlockGoal.holdOrDrop(m, pos, () -> ModBlocks.KIWI.sapling().get().asItem(), j);
                    }
                    m.playSound(SoundEvents.SHOVEL_FLATTEN.value(), 1.0F, 1.0F);
                    m.level().setBlock(pos, Blocks.DIRT.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public Kiwi(EntityType<? extends Animal> p_27557_, Level p_27558_) {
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
        return ModEntityTypes.KIWI.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.HONEYCOMB);
    }
}