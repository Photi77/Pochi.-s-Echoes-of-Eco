package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.custom.base.FlappingBird;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.entity.ModEntityTypes;

import javax.annotation.Nullable;
import net.pochi.pochimod.entity.ai.ForageBlockGoal;

public class GuyanaRupicola extends FlappingBird {

    public GuyanaRupicola(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.is(Blocks.OAK_LEAVES))
                .resetWait()
                .action((m, state, pos) -> {
                    int j = 1 + m.level().getRandom().nextInt(2);
                    ForageBlockGoal.holdOrDrop(m, pos, () -> Items.APPLE, j);
                    m.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                    m.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4));
    }



    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.GUYANA_RUPICOLA.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }






    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.APPLE);
    }

}
