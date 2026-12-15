package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.custom.base.WalkingAnimal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import org.jetbrains.annotations.Nullable;
import net.pochi.pochimod.entity.ai.ForageBlockGoal;

public class MiniHipo extends WalkingAnimal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON_SLICE,Items.WHEAT, ModItems.CABBAGE_LEAF.get());

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.is(Blocks.MELON))
                .stepSound(SoundEvents.HORSE_STEP)
                .action((m, state, pos) -> {
                    int j = 1 + m.level().getRandom().nextInt(2);
                    ForageBlockGoal.holdOrDrop(m, pos, () -> Items.MELON_SLICE, j, 10);
                    m.playSound(SoundEvents.AXE_STRIP.value(), 1.0F, 1.0F);
                    m.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4));
    }

    public MiniHipo(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }





    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.MINI_HIPO.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.MELON_SLICE);
    }
}
