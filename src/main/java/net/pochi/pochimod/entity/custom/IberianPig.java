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

public class IberianPig extends WalkingAnimal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON,Items.WHEAT, ModItems.CABBAGE_LEAF.get());

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.is(Blocks.MYCELIUM))
                .waitTicks(60)
                .resetWait()
                .action((m, state, pos) -> {
                    // 菌糸を掘ってキノコ（80%）か柄（20%）
                    int j = 1 + m.level().getRandom().nextInt(2);
                    if (m.getRandom().nextInt(100) >= 20) {
                        ForageBlockGoal.holdOrDrop(m, pos, () -> m.getRandom().nextInt(2) == 0 ? Items.BROWN_MUSHROOM : Items.RED_MUSHROOM, j);
                    } else {
                        ForageBlockGoal.holdOrDrop(m, pos, Blocks.MUSHROOM_STEM::asItem, j);
                    }
                    m.playSound(SoundEvents.SHOVEL_FLATTEN.value(), 1.0F, 1.0F);
                    m.level().setBlock(pos, Blocks.DIRT.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4));
    }

    public IberianPig(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }





    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.IBERIAN_PIG.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.HONEYCOMB);
    }
}